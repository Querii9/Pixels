import dev.nonit0.orilla.*;
import java.awt.*; import java.awt.image.BufferedImage; import java.io.File; import java.util.Locale; import javax.imageio.*;
/** El widget con música, luces y pez, con los textos como los pone Pintor. Argumentos: letra.ttf, salida.png, salida.gif */
public class VistaMusica {
 static final int W=195,H=205,S=3; static Font letra;
 static Escena.Cancion cancion(boolean suena,String t,String a,boolean foto){ Escena.Cancion c=new Escena.Cancion(); c.suena=suena;c.titulo=t;c.artista=a; if(!foto)return c; int n=Escena.PORTADA; c.portada=new int[n*n];
  for(int y=0;y<n;y++)for(int x=0;x<n;x++){ boolean sol=(x-10)*(x-10)+(y-9)*(y-9)<30, ola=y>12+2*Math.sin(x*.7); int v=ola?40:sol?250:90+y*6; c.portada[y*n+x]=v<<16|v<<8|v;} return c; }
 static Escena.Estado estado(int cielo,int momento,int hora,float r,int g){ Escena.Estado e=new Escena.Estado(); e.cielo=cielo;e.momento=momento;e.hora=hora;e.recorrido=r;e.grados=g;e.fase=.45f; e.temps=new float[24];e.moja=new boolean[24]; for(int q=0;q<24;q++){e.temps[q]=10-6*(float)Math.cos((q-3)*Math.PI/12);e.moja[q]=q>14&&q<17;} return e; }
 static String corta(Graphics2D g,String s,int cabe){ if(g.getFontMetrics().stringWidth(s)<=cabe)return s; while(g.getFontMetrics().stringWidth(s+"…")>cabe)s=s.substring(0,s.length()-1); return s+"…"; }
 static BufferedImage pinta(Escena.Estado e,int h,int n,String lugar,String texto){ Escena q=new Escena(W,h,e); int[] p=q.pinta(n); BufferedImage o=new BufferedImage(W*S,h*S,1);
  for(int y=0;y<h*S;y++)for(int x=0;x<W*S;x++)o.setRGB(x,y,p[y/S*W+x/S]);
  Graphics2D g=o.createGraphics(); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON); Color claro=new Color(q.pal[5]),medio=new Color(q.pal[4]);
  g.setColor(claro); g.setFont(letra.deriveFont(14f*S)); g.drawString(lugar,q.margen*S,(q.margen+8)*S); g.setFont(letra.deriveFont(10.5f*S)); g.drawString(texto,q.margen*S,(q.margen+20)*S); if(e.faltan>=0)g.drawString("Japó: "+e.faltan+" dies",q.margen*S,(q.margen+31)*S);
  if(e.cancion!=null&&q.franja>0){ int x=q.inicioCancion()*S,cabe=(q.centroMando(0)-9)*S-x; g.setFont(letra.deriveFont(11f*S)); g.drawString(corta(g,e.cancion.titulo,cabe),x,(q.cimaFranja()+12)*S); g.setFont(letra.deriveFont(9f*S)); g.setColor(medio); g.drawString(corta(g,e.cancion.artista,cabe),x,(q.cimaFranja()+22)*S); }
  if(q.conBarras){ g.setFont(letra.deriveFont(9f*S)); g.setColor(medio); for(int i=0;i<24;i+=6){String s=i+":00"; g.drawString(s,Math.max(q.centroBarra(i),q.margen+8)*S-g.getFontMetrics().stringWidth(s)/2f,(q.baseBarras()+10)*S);}
   g.setFont(letra.deriveFont(11f*S)); g.setColor(claro); String s=e.hora+":00"; float x=Math.max(q.margen+8,Math.min(W-q.margen-8,q.centroBarra(e.hora)))*S; g.drawString(s,x-g.getFontMetrics().stringWidth(s)/2f,(q.baseBarras()-21)*S);
   Cuadro t=Dibujo.play(5); for(int j=0;j<t.h;j++)for(int i=0;i<t.w;i++)if(t.t[j*t.w+i]>=0){g.fillRect((W-q.margen-7+i)*S,(q.suelo-8+j)*S,S,S);} }
  return o; }
 public static void main(String[] a) throws Exception { letra=Font.createFont(Font.TRUETYPE_FONT,new File(a[0]));
  BufferedImage o=new BufferedImage(W*S*3+20,H*S*2+10,1); Graphics2D g=o.createGraphics();
  Escena.Estado e=estado(0,Escena.NOCHE,22,.35f,8); e.cancion=cancion(true,"Nit al llac","Els de la barca",true); g.drawImage(pinta(e,H,1,"Vora el llac","Nit serena"),0,0,null);
  e=estado(0,Escena.OCASO,18,.96f,12); e.cancion=cancion(true,"Una cançó amb el títol molt llarg","Un grup",true); g.drawImage(pinta(e,H,2,"Vora el llac","Posta 17:25"),W*S+10,0,null);
  e=estado(1,Escena.DIA,13,.5f,17); e.cancion=cancion(false,"En pausa","Els de la barca",false); g.drawImage(pinta(e,H,0,"Vora el llac","Núvols i clarianes"),2*(W*S+10),0,null);
  e=estado(0,Escena.MANANA,10,.3f,15); e.pez=4;e.pezX=.3f; g.drawImage(pinta(e,H,0,"Vora el llac","Cel serè"),0,H*S+10,null);
  e=estado(0,Escena.NOCHE,23,.45f,6); e.luces=2; g.drawImage(pinta(e,H,0,"Vora el llac","Nit serena"),W*S+10,H*S+10,null);
  e=estado(4,Escena.DIA,15,.5f,11); e.cancion=cancion(true,"Petita","Mida petita",true); g.drawImage(pinta(e,100,0,"El llac","Pluja"),2*(W*S+10),H*S+10,null);
  e=estado(0,Escena.DIA,12,.5f,14); e.cancion=cancion(true,"Mitjana","Widget de 150",true); g.drawImage(pinta(e,100,3,"El llac","Cel serè"),2*(W*S+10),H*S+10+310,null);
  ImageIO.write(o,"png",new File(a[1]));
  // Una noche con música en la que salta un pez, a 140 ms por imagen
  new File(a[2]).mkdirs(); for(int k=0;k<48;k++){ e=estado(0,Escena.NOCHE,22,.35f,8); e.cancion=cancion(true,"Nit al llac","Els de la barca",true); int pez=k-20; if(pez>=1&&pez<=Escena.PASOS_PEZ){e.pez=pez;e.pezX=.25f;} ImageIO.write(pinta(e,H,k/3%4,"Vora el llac","Nit serena"),"png",new File(a[2],String.format("%02d.png",k))); }
 }}
