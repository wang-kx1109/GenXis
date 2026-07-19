#!/usr/bin/env python3
"""
纯标准库 PNG 处理:解码 RGBA → 去背景(从边角洪水填充接近背景色的连通区域置透明)
→ 可选降采样 → 重新编码 PNG。无 Pillow/numpy 依赖。
用法: process_npc_png.py <in.png> <out.png> [target_width]
"""
import struct, zlib, sys
from collections import deque

def read_png(path):
    with open(path, "rb") as f:
        data = f.read()
    assert data[:8] == b"\x89PNG\r\n\x1a\n", "not a png"
    pos = 8
    width=height=bitdepth=colortype=None
    idat = bytearray()
    while pos < len(data):
        length = struct.unpack(">I", data[pos:pos+4])[0]; pos+=4
        ctype = data[pos:pos+4]; pos+=4
        body = data[pos:pos+length]; pos+=length
        crc = data[pos:pos+4]; pos+=4  # skip crc
        if ctype == b"IHDR":
            width,height,bitdepth,colortype,comp,filt,inter = struct.unpack(">IIBBBBB", body)
        elif ctype == b"IDAT":
            idat.extend(body)
        elif ctype == b"IEND":
            break
    assert colortype in (2,6), f"only RGB/RGBA supported, got colortype {colortype}"
    assert bitdepth == 8
    raw = zlib.decompress(bytes(idat))
    bpp = 3 if colortype==2 else 4
    stride = width*bpp
    pixels = bytearray(stride*height)
    prev = bytearray(stride)
    out_off=0; in_off=0
    # process per scanline with filters
    for y in range(height):
        ft = raw[in_off]; in_off+=1
        line = raw[in_off:in_off+stride]; in_off+=stride
        recon = bytearray(stride)
        if ft==0:
            recon[:] = line
        elif ft==1:  # Sub
            for i in range(stride):
                a = recon[i-bpp] if i>=bpp else 0
                recon[i] = (line[i]+a)&255
        elif ft==2:  # Up
            for i in range(stride):
                recon[i] = (line[i]+prev[i])&255
        elif ft==3:  # Average
            for i in range(stride):
                a = recon[i-bpp] if i>=bpp else 0
                b = prev[i]
                recon[i] = (line[i]+((a+b)>>1))&255
        elif ft==4:  # Paeth
            for i in range(stride):
                a = recon[i-bpp] if i>=bpp else 0
                b = prev[i]
                c = prev[i-bpp] if i>=bpp else 0
                p = a+b-c
                pa=abs(p-a); pb=abs(p-b); pc=abs(p-c)
                pr = a if (pa<=pb and pa<=pc) else (b if pb<=pc else c)
                recon[i] = (line[i]+pr)&255
        else:
            raise ValueError(f"bad filter {ft}")
        pixels[out_off:out_off+stride]=recon; out_off+=stride
        prev = recon
    return width,height,bpp,pixels

def write_png(path,width,height,bpp,pixels):
    # force filter 0 per scanline
    stride = width*bpp
    raw = bytearray()
    for y in range(height):
        raw.append(0)
        raw.extend(pixels[y*stride:(y+1)*stride])
    idat = zlib.compress(bytes(raw),9)
    def chunk(typ,body):
        return struct.pack(">I",len(body))+typ+body+struct.pack(">I",zlib.crc32(typ+body)&0xffffffff)
    out = bytearray(b"\x89PNG\r\n\x1a\n")
    ihdr = struct.pack(">IIBBBBB",width,height,8,(6 if bpp==4 else 2),0,0,0)
    out += chunk(b"IHDR",ihdr)
    out += chunk(b"IDAT",idat)
    out += chunk(b"IEND",b"")
    with open(path,"wb") as f:
        f.write(out)

def remove_bg(width,height,bpp,pixels,tol=36):
    # sample corner colors as background seeds
    stride=width*bpp
    def px(x,y):
        o=y*stride+x*bpp
        return (pixels[o],pixels[o+1],pixels[o+2],pixels[o+3] if bpp==4 else 255)
    seeds=[(0,0),(width-1,0),(0,height-1),(width-1,height-1)]
    bg_colors=set()
    for (x,y) in seeds:
        r,g,b,a=px(x,y)
        if a>0: bg_colors.add((r,g,b))
    # flood fill from all border pixels close to any bg color
    alpha_idx = 3 if bpp==4 else None
    if bpp!=4:
        # promote to RGBA
        new=bytearray(width*height*4)
        for y in range(height):
            for x in range(width):
                o=y*stride+x*3; no=y*width*4+x*4
                new[no:no+3]=pixels[o:o+3]; new[no+3]=255
        pixels=new; bpp=4; stride=width*4
    def close(r,g,b):
        for (br,bg,bb) in bg_colors:
            if (r-br)**2+(g-bg)**2+(b-bb)**2 <= tol:
                return True
        return False
    q=deque()
    vis=bytearray(width*height)
    def push(x,y):
        if 0<=x<width and 0<=y<height and not vis[y*width+x]:
            vis[y*width+x]=1; q.append((x,y))
    for x in range(width):
        push(x,0); push(x,height-1)
    for y in range(height):
        push(0,y); push(width-1,y)
    while q:
        x,y=q.popleft()
        o=y*stride+x*4
        r,g,b,a=pixels[o],pixels[o+1],pixels[o+2],pixels[o+3]
        if a==0:
            continue
        if close(r,g,b):
            pixels[o+3]=0
            push(x+1,y);push(x-1,y);push(x,y+1);push(x,y-1)
    return width,height,bpp,pixels

def downscale(width,height,bpp,pixels,tw):
    if tw>=width: return width,height,bpp,pixels
    th = max(1,int(height*tw/width))
    out=bytearray(tw*th*4)
    # simple box average
    for oy in range(th):
        y0=oy*height//th; y1=(oy+1)*height//th
        for ox in range(tw):
            x0=ox*width//tw; x1=(ox+1)*width//tw
            sr=sg=sb=sa=0; n=0
            for yy in range(y0,y1):
                base=yy*width*4
                for xx in range(x0,x1):
                    o=base+xx*4
                    sr+=pixels[o]; sg+=pixels[o+1]; sb+=pixels[o+2]; sa+=pixels[o+3]; n+=1
            no=oy*tw*4+ox*4
            out[no]=sr//n; out[no+1]=sg//n; out[no+2]=sb//n; out[no+3]=sa//n
    return tw,th,4,out

def main():
    src=sys.argv[1]; dst=sys.argv[2]
    tw=int(sys.argv[3]) if len(sys.argv)>3 else 0
    w,h,bpp,px=read_png(src)
    print(f"in: {w}x{h} bpp={bpp}")
    w,h,bpp,px=remove_bg(w,h,bpp,px)
    # stats
    transp=sum(1 for i in range(3,len(px),4) if px[i]<32)
    print(f"after bg removal: transparent {transp/(w*h)*100:.1f}%")
    if tw:
        w,h,bpp,px=downscale(w,h,bpp,px,tw)
        print(f"downscaled: {w}x{h}")
    write_png(dst,w,h,bpp,px)
    print(f"wrote {dst} ({w}x{h})")

if __name__=="__main__":
    main()
