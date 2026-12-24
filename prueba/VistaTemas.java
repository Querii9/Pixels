import dev.nonit0.orilla.*;
import java.awt.*; import java.awt.image.BufferedImage; import java.io.File; import javax.imageio.ImageIO;
/** Navidad y Japón. Argumentos: letra.ttf, carpeta de salida. */
public class VistaTemas { public static void main(String[] a) throws Exception {
 VistaMusica.letra=Font.createFont(Font.TRUETYPE_FONT,new File(a[0])); new File(a[1]).mkdirs(); int an=585,al=615;
 Object[][] v={{Tema.NAVIDAD,0,0,21,.35f,4,"Vora el llac","Nit serena",30},{Tema.NAVIDAD,0,3,13,.5f,11,"Vora el llac","Cel serè",30},{Tema.JAPON,0,1,7,.04f,2,"Fujiyoshida","Surt el sol 6:51",-1},
  {Tema.TOKIO,0,0,20,.2f,5,"Tòquio","Nit serena",-1},{Tema.OSAKA,0,4,17,.95f,8,"Osaka","Posta 17:08",-1},{Tema.JAPON,5,3,12,.5f,-1,"Hakone","Neu",-1}};
 for(int n=0;n<4;n++){ BufferedImage o=new BufferedImage(an*3+20,al*2+10,1); for(int i=0;i<6;i++){ Object[] q=v[i]; Escena.Estado e=VistaMusica.estado((int)q[1],(int)q[2],(int)q[3],(float)q[4],(int)q[5]); e.tema=(int)q[0]; e.faltan=(int)q[8];
   if(i==3)e.cancion=VistaMusica.cancion(true,"Nit a Shibuya","Els de la barca",true);
   o.createGraphics().drawImage(VistaMusica.pinta(e,205,n,(String)q[6],(String)q[7]),i%3*(an+10),i/3*(al+10),null);} ImageIO.write(o,"png",new File(a[1],n+".png")); }
 BufferedImage o=new BufferedImage(an*4+30,al,1); int k=0; for(int[] t:new int[][]{{Tema.TOKIO,3},{Tema.OSAKA,0},{Tema.NAVIDAD,4},{Tema.JAPON,0}}){ Escena.Estado e=VistaMusica.estado(0,t[1],12,.5f,9); e.tema=t[0]; if(k==3)e.faltan=1; o.createGraphics().drawImage(VistaMusica.pinta(e,k==1?100:205,0,"Prova","Prova"),k++*(an+10),0,null);} ImageIO.write(o,"png",new File(a[1],"extra.png")); }}
