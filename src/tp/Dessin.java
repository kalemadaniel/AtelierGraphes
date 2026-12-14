package tp;

import java.awt.*;
import java.awt.geom.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import javax.swing.JPanel;

/** Dessin circulaire des sommets et des arcs pondérés.
 * @author Cybor Kalema Daniel Jonathan
 */
class Dessin extends JPanel {
    private final BigDecimal[][] poids;
    private final Color encre = new Color(34,69,112);

    Dessin(BigDecimal[][] poids) {
        this.poids = poids;
        int taille = Math.max(290, poids.length * 62);
        setPreferredSize(new Dimension(taille, taille));
        setBackground(Color.WHITE);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(1.7f));
        g.setFont(getFont().deriveFont(Font.BOLD,13f));
        int n = poids.length;
        double rayon = n == 1 ? 0 : Math.min(getWidth(),getHeight())/2.0 - 67;
        double[] x = new double[n], y = new double[n];
        ArrayList<Rectangle> zones = new ArrayList<>();
        for (int i=0; i<n; i++) {
            double angle = 2*Math.PI*i/n - Math.PI/2;
            x[i] = getWidth()/2.0 + rayon*Math.cos(angle);
            y[i] = getHeight()/2.0 + rayon*Math.sin(angle);
            zones.add(new Rectangle((int)x[i]-17,(int)y[i]-17,34,34));
        }
        // Tracer toutes les flèches avant les étiquettes pour garder les poids lisibles.
        g.setColor(encre);
        for (int i=0; i<n; i++) {
            for (int j=0; j<n; j++) {
                if (poids[i][j]==null) continue;
                Graphics2D trait = (Graphics2D)g.create();
                trait.translate(x[i],y[i]);
                if (i==j) {
                    trait.rotate(2*Math.PI*i/n);
                    trait.draw(new CubicCurve2D.Double(-10,-13,-38,-52,38,-52,10,-13));
                    fleche(trait,10,-13,Math.atan2(39,-28));
                } else {
                    // Décaler deux arcs réciproques de part et d'autre de la droite.
                    double ecart = poids[j][i]==null ? 0 : 7;
                    double bord = Math.sqrt(16*16-ecart*ecart);
                    double longueur = Point2D.distance(x[i],y[i],x[j],y[j]);
                    trait.rotate(Math.atan2(y[j]-y[i],x[j]-x[i]));
                    trait.draw(new Line2D.Double(bord,ecart,longueur-bord,ecart));
                    fleche(trait,longueur-bord,ecart,0);
                }
                trait.dispose();
            }
        }
        for (int i=0; i<n; i++) {
            for (int j=0; j<n; j++) {
                if (poids[i][j]==null) continue;
                String texte = Parcours.nombre(poids[i][j]);
                int largeur = g.getFontMetrics().stringWidth(texte)+10;
                Rectangle casePoids = new Rectangle(largeur,20);
                // Essayer plusieurs positions le long de l'arc en cas de croisement.
                for (double part : new double[]{0.4,0.6,0.3,0.7,0.5,0.2,0.8}) {
                    double angle = 2*Math.PI*i/n - Math.PI/2;
                    double cx = i==j ? x[i]+49*Math.cos(angle) : x[i]+part*(x[j]-x[i]);
                    double cy = i==j ? y[i]+49*Math.sin(angle) : y[i]+part*(y[j]-y[i]);
                    if (i!=j && poids[j][i]!=null) {
                        double direction = Math.atan2(y[j]-y[i],x[j]-x[i]);
                        cx -= 14*Math.sin(direction);
                        cy += 14*Math.cos(direction);
                    }
                    casePoids.setLocation(Math.max(0,Math.min(getWidth()-largeur,(int)cx-largeur/2)),(int)cy-10);
                    if (zones.stream().noneMatch(casePoids::intersects)) break;
                }
                zones.add(casePoids);
                g.setColor(i==j ? new Color(255,165,0) : new Color(229,240,251));
                g.fillRoundRect(casePoids.x,casePoids.y,largeur,20,8,8);
                g.setColor(encre);
                g.drawString(texte,casePoids.x+5,casePoids.y+15);
            }
            g.setColor(new Color(15,105,96));
            g.fill(new Ellipse2D.Double(x[i]-16,y[i]-16,32,32));
            g.setColor(Color.WHITE);
            String nom = Parcours.nom(i);
            g.drawString(nom,(int)x[i]-g.getFontMetrics().stringWidth(nom)/2,(int)y[i]+5);
        }
        g.dispose();
    }

    // La pointe indique le sens de circulation de l'arc.
    private void fleche(Graphics2D g,double x,double y,double angle) {
        for (double a : new double[]{angle-0.45, angle+0.45})
            g.draw(new Line2D.Double(x,y,x-10*Math.cos(a),y-10*Math.sin(a)));
    }
}