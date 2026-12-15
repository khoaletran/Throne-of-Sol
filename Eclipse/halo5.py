# Shared sunburst, eight bell niches and contrasting eclipse materials.
def halo5(solar):
 gold='waxed_cut_copper' if solar else 'gold_block'
 dark='polished_blackstone' if solar else 'deepslate_tiles'
 light='shroomlight' if solar else 'pearlescent_froglight'
 z=0 if solar else 7
 # Inlay only walking surfaces. Never replace a socket or pedestal.
 for n in range(8):
  a=n*pi/4
  for k in range(2,9):
   x,v=round(k*sin(a)),z+round(k*cos(a))
   mat=light if k in (3,8) else gold if k%2 else dark
   lines.append(f'execute if block ~{x} ~1 ~{v} air unless block ~{x} ~ ~{v} air unless block ~{x} ~ ~{v} lodestone run setblock ~{x} ~ ~{v} {mat}')
  x,v=round(15*sin(a+pi/8)),z+round(15*cos(a+pi/8))
  # Suspended votive bells under an octagonal canopy.
  for h,mat in [(13,dark),(12,gold),(11,'chain'),(10,'chain'),(9,'bell[attachment=ceiling]')]:
   lines.append(f'setblock ~{x} ~{h} ~{v} {mat} keep')
 for r,h,mat in [(15,13,dark),(14,13,gold),(12,15,gold),(11,15,dark),(6,18,gold),(5,18,light)]:
  for x,v in sorted({(round(r*sin(k*pi/90)),z+round(r*cos(k*pi/90))) for k in range(180)}):
   lines.append(f'setblock ~{x} ~{h} ~{v} {mat} keep')
 for n in range(8):
  a=(n+.5)*pi/4
  for r in range(5,16):
   x,v=round(r*sin(a)),z+round(r*cos(a))
   for h in range(18-(r-5)//2,20-(r-5)//2):
    lines.append(f'setblock ~{x} ~{h} ~{v} '+(light if r in (8,12) else dark)+' keep')
