import java.text.SimpleDateFormat
import java.time.LocalDate;
import java.util.List;

/**
    LIBRAIRIE DE GESTION DES HORAIRES
*/

class Horaire {
    int heure
    int minute
    int jour
    int jourSemaine
    int mois
    int annee

    /**
        CONSTANTES
    */

    int LUNDI = 1
    int JEUDI = 4
    int VENDREDI = 5
    int SAMEDI = 6
    int DIMANCHE = 7

    int JANVIER = 1
    int FEVRIER = 2
    int MARS = 3
    int AVRIL = 4
    int MAI = 5
    int JUIN = 6
    int JUILLET = 7
    int AOUT = 8
    int SEPTEMBRE = 9
    int OCTOBRE = 10
    int NOVEMBRE = 11
    int DECEMBRE = 12

    /** 
        Si aucun argument n'est passé le constructeur initialise les horaires par rapport a l'heure courante
    */
    Horaire() {
        Date date = new Date()
        heure = new SimpleDateFormat("k").format(date) as Integer
        minute = new SimpleDateFormat("mm").format(date) as Integer
        jour = new SimpleDateFormat("d").format(date) as Integer
        jourSemaine = new SimpleDateFormat("u").format(date) as Integer
        mois = new SimpleDateFormat("M").format(date) as Integer
        annee = new SimpleDateFormat("y").format(date) as Integer
    }

    String horairesEtendus() {
        String horaires_etendus = "horaires_etendus_non"

        // HNO
        if (heure<8 || heure > 21 || jourSemaine == DIMANCHE || estFerie()) {
            horaires_etendus = "horaires_etendus_hno"
            return horaires_etendus
        }

        // HE 
        if ((LUNDI - 1<jourSemaine && jourSemaine<SAMEDI && (heure == 8 && minute<30 || 18<heure && heure<23)) || jourSemaine == SAMEDI) {
            horaires_etendus = "horaires_etendus_oui"
            return horaires_etendus
        }

        // HC
        return horaires_etendus
    }

    String jourTraitementHorairesEtendus() {
        String bf020_jour = "bf020_jour_lj"

        if (jourSemaine == VENDREDI) {
            bf020_jour = "bf020_jour_v"
            return bf020_jour
        }
        if (jourSemaine == SAMEDI) {
            bf020_jour = "bf020_jour_s"
            return bf020_jour
        }
        return bf020_jour
    }

    String heureTraitementHorairesEtendus() {
        String bf020_heure_ticket = "bf020_heure_ticket_"

        if (jourSemaine == VENDREDI) {
            bf020_heure_ticket += "v"
            if (7<heure && heure<16) {
                bf020_heure_ticket += "8"
                return bf020_heure_ticket
            }
            if (15<heure && heure<19) {
                bf020_heure_ticket += "16"
                return bf020_heure_ticket
            }
            if (18<heure && heure<23) {
                bf020_heure_ticket += "19"
                return bf020_heure_ticket
            }
        }

        if (jourSemaine == SAMEDI) {
            bf020_heure_ticket += "s"
            if ((7<heure && heure<15) || (heure == 15 && minute<30)) {
                bf020_heure_ticket += "8"
                return bf020_heure_ticket
            }
            if ((heure == 15 && minute > 29) || (15<heure && heure<19)) {
                bf020_heure_ticket += "15"
                return bf020_heure_ticket

            }
            if (18<heure && heure<23) {
                bf020_heure_ticket += "19"
                return bf020_heure_ticket
            }
        }

        // cas par defaut
        return "bf020_heure_ticket_autre"
    }

    String plageTraitementHorairesEtendus() {
        if (7<heure && heure<19) {
            return "bf020_plage_8"
        }
        if (18<heure && heure<23) {
            return "bf020_plage_19"
        }
        return ""
    }

    // A utiliser dans le cas Assemblee
    boolean horairesOuvertsFixes() {
        if ((LUNDI - 1<jourSemaine && jourSemaine<SAMEDI) && (7<heure && heure<19) && !estFerie()) {
            return true
        }
        return false
    }

    boolean propositionPra4G() {
        if (((jourSemaine == VENDREDI && heure > 15) || ((jourSemaine == SAMEDI && (heure<15 || (heure == 15 && minute<30))))) && !estFerie()) {
            return true
        }
        return false
    }

    boolean ouverturePME() {
        if ((((0<jourSemaine && jourSemaine<VENDREDI) && (8<heure & heure<18)) || (jourSemaine == VENDREDI && (8<heure && heure<17))) && !estFerie()) {
            return true
        }
        return false
    }

    /**
        SECTION QUI CALCULE LES JOURS FERIES DE L'ANNEE
        utilisation de https://github.com/BouyguesTelecom/JoursOuvres
    */

    List<LocalDate> joursFeries() {
        return Arrays.asList(jourDeLAn(), lundiDePaques(), feteDuTravail(), victoireDesAllies(),
            ascension(), lundiDePentecote(), feteNationale(), assomption(), toussaint(),
            armistice(), noel());
    }

    boolean estFerie() {
        LocalDate today = LocalDate.of(annee, mois, jour)
        if (joursFeries().contains(today)) {
            return true
        }
        return false
    }

    LocalDate paques() {

        // cycle de Méton
        int n = annee % 19;
        // centaine de l'annee
        int c = annee / 100;
        // rang de l'annee
        int u = annee % 100;
        int s = c / 4;
        int t = c % 4;
        // cycle de proemtose
        int p = (c + 8) / 25;
        // proemptose
        int q = (c - p + 1) / 3;
        // épacte
        int e = (19 * n + c - s - q + 15) % 30;
        int b = u / 4;
        int d = u % 4;
        // lettre dominicale
        int l = (32 + 2 * t + 2 * b - e - d) % 7;
        // correction
        int h = (n + 11 * e + 22 * l) / 451;
        int f = e + l - 7 * h + 114;
        int mois = f / 31;
        int jours = f % 31 + 1;

        return LocalDate.of(annee, mois, jours);
    }

    LocalDate lundiDePaques() {
        return paques().plusDays(1);
    }

    LocalDate ascension() {
        return paques().plusDays(39);
    }

    LocalDate lundiDePentecote() {
        return paques().plusDays(50);
    }

    LocalDate jourDeLAn() {
        return LocalDate.of(annee, JANVIER, 1);
    }

    LocalDate feteDuTravail() {
        return LocalDate.of(annee, MAI, 1);
    }

    LocalDate victoireDesAllies() {
        return LocalDate.of(annee, MAI, 8);
    }

    LocalDate feteNationale() {
        return LocalDate.of(annee, JUILLET, 14);
    }

    LocalDate toussaint() {
        return LocalDate.of(annee, NOVEMBRE, 1);
    }

    LocalDate assomption() {
        return LocalDate.of(annee, AOUT, 15);
    }

    LocalDate armistice() {
        return LocalDate.of(annee, NOVEMBRE, 11);
    }

    LocalDate noel() {
        return LocalDate.of(annee, DECEMBRE, 25);
    }
}