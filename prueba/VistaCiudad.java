import dev.nonit0.orilla.*;
import java.awt.*; import java.awt.image.BufferedImage; import java.io.File; import javax.imageio.ImageIO;
/** Tokio u Osaka con distinta luz. Argumentos: letra.ttf, carpeta de salida, tokio u osaka. */
public class VistaCiudad { static boolean osaka; static BufferedImage u(int cielo,int m,int hora,float r,int g,String t,boolean mus,int alto,int n,int pez,int luces){ Escena.Estado e=VistaMusica.estado(cielo,m,hora,r,g); e.tema=osaka?Tema.OSAKA:Tema.TOKIO; e.pez=pez; e.luces=luces; if(mus)e.cancion=VistaMusica.cancion(true,osaka?"Nit a Dotonbori":"Nit a Shibuya","Els del carrer",true); return VistaMusica.pinta(e,alto,n,osaka?"Osaka":"Tòquio",t); }
 public static void main(String[] a) throws Exception { osaka=a[2].equals("osaka"); VistaMusica.letra=Font.createFont(Font.TRUETYPE_FONT,new File(a[0])); new File(a[1]).mkdirs(); int an=585,al=615;
 BufferedImage o=new BufferedImage(an*3+20,al*2+10,1); Graphics2D g=o.createGraphics();
 g.drawImage(u(0,0,20,.45f,5,"Nit serena",false,205,1,0,0),0,0,null); g.drawImage(u(0,3,13,.7f,9,"Cel serè",false,205,1,5,0),an+10,0,null); g.drawImage(u(0,4,17,.8f,7,"Posta 16:45",false,205,1,0,0),2*an+20,0,null);
 g.drawImage(u(4,0,22,.5f,4,"Pluja",true,205,1,0,0),0,al+10,null); g.drawImage(u(5,3,11,.5f,0,"Neu",false,205,1,0,0),an+10,al+10,null); g.drawImage(u(0,0,21,.5f,5,"Nit serena",true,100,1,0,0),2*an+20,al+10,null); g.drawImage(u(0,0,3,.5f,5,"Nit serena",false,100,1,0,2),2*an+20,al+320,null);
 ImageIO.write(o,"png",new File(a[1],a[2]+".png"));
 for(int k=0;k<36;k++){ int p=k-14; ImageIO.write(u(0,0,20,.45f,5,"Nit serena",true,205,k/3%4,p>=1&&p<=9?p:0,0),"png",new File(a[1],String.format("t%02d.png",k))); } }}
