import dev.nonit0.orilla.*;
import java.awt.*; import java.awt.image.BufferedImage; import java.io.File; import javax.imageio.ImageIO;
/** La plaza de Caldes todo el año, la feria y los Reyes. Argumentos: letra.ttf, carpeta de salida. */
public class VistaCaldes { static BufferedImage u(int tema,int cielo,int m,int hora,float r,int g,String t,boolean nav,boolean rey,boolean mus,int alto,int n,int pez){ Escena.Estado e=VistaMusica.estado(cielo,m,hora,r,g); e.tema=tema; e.navidad=nav; e.reyes=rey; e.pez=pez; if(mus)e.cancion=VistaMusica.cancion(true,"Nit de fira","Els de la plaça",true); return VistaMusica.pinta(e,alto,n,tema==Tema.CALDES?"Caldes":"Vora el llac",t); }
 public static void main(String[] a) throws Exception { VistaMusica.letra=Font.createFont(Font.TRUETYPE_FONT,new File(a[0])); new File(a[1]).mkdirs(); int an=585,al=615, C=Tema.CALDES;
 BufferedImage o=new BufferedImage(an*3+20,al*2+10,1); Graphics2D g=o.createGraphics();
 g.drawImage(u(C,0,0,19,.2f,6,"Nit serena",true,false,false,205,1,0),0,0,null); g.drawImage(u(C,0,3,13,.62f,24,"Cel serè",false,false,false,205,1,0),an+10,0,null); g.drawImage(u(C,0,4,18,.9f,14,"Posta 17:25",false,false,true,205,1,0),2*an+20,0,null);
 g.drawImage(u(C,0,0,20,.3f,5,"Nit serena",true,true,false,205,1,0),0,al+10,null); g.drawImage(u(C,4,3,16,.5f,10,"Pluja",true,false,false,205,1,0),an+10,al+10,null); g.drawImage(u(Tema.NAVIDAD,0,0,20,.45f,5,"Nit serena",false,true,false,205,1,0),2*an+20,al+10,null);
 ImageIO.write(o,"png",new File(a[1],"caldes.png"));
 for(int k=0;k<36;k++){ int p=k-14; ImageIO.write(u(C,0,0,19,.2f,6,"Nit serena",true,false,true,205,k/3%4,p>=1&&p<=9?p:0),"png",new File(a[1],String.format("t%02d.png",k))); } }}
