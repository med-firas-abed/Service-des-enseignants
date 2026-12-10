package champollion;

import java.util.Date;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
	Salle salle;

	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");
		salle = new Salle("B12", 30);
	}

	private Intervention intervention(UE ue, TypeIntervention type, int duree) {
		return new Intervention(salle, ue, untel, type, new Date(), duree, 8);
	}

	// ---------- Personne ----------

	@Test
	public void testNomEtEmail() {
		assertEquals("untel", untel.getNom());
		assertEquals("untel@gmail.com", untel.getEmail());
	}

	// ---------- heuresPrevues / heuresPrevuesPourUE / ajouteEnseignement ----------

	@Test
	public void testNouvelEnseignantSansService() {
		assertEquals(0, untel.heuresPrevues(),
			"Un nouvel enseignant doit avoir 0 heures prévues");
		assertEquals(0, untel.heuresPrevuesPourUE(uml),
			"Aucune heure prévue dans une UE non affectée");
	}

	@Test
	public void testAjouteHeures() {
		// 10h TD pour UML
		untel.ajouteEnseignement(uml, 0, 10, 0);
		assertEquals(10, untel.heuresPrevuesPourUE(uml),
			"L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

		// 20h TD pour UML
		untel.ajouteEnseignement(uml, 0, 20, 0);
		assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
			"L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");
	}

	@Test
	public void testEquivalentTD() {
		untel.ajouteEnseignement(uml, 10, 0, 0);   // 15
		untel.ajouteEnseignement(java, 0, 0, 20);  // 15
		assertEquals(15, untel.heuresPrevuesPourUE(uml), "1h CM = 1,5h eq. TD");
		assertEquals(15, untel.heuresPrevuesPourUE(java), "1h TP = 0,75h eq. TD");
		assertEquals(30, untel.heuresPrevues());
	}

	@Test
	public void testArrondi() {
		untel.ajouteEnseignement(uml, 1, 0, 0);    // 1,5 -> 2
		assertEquals(2, untel.heuresPrevuesPourUE(uml));
		untel.ajouteEnseignement(java, 0, 0, 1);   // 0,75 -> 1
		assertEquals(1, untel.heuresPrevuesPourUE(java));
		assertEquals(2, untel.heuresPrevues(), "1,5 + 0,75 = 2,25 -> 2");
	}

	@Test
	public void testExempleMain() {
		UE web = new UE("Technologies web");
		untel.ajouteEnseignement(uml, 12, 20, 20); // 18 + 20 + 15 = 53
		untel.ajouteEnseignement(web, 8, 20, 30);  // 12 + 20 + 22,5 = 54,5
		assertEquals(53, untel.heuresPrevuesPourUE(uml));
		assertEquals(108, untel.heuresPrevues(), "53 + 54,5 = 107,5 -> 108");
	}

	@Test
	public void testAjouteEnseignementCumule() {
		untel.ajouteEnseignement(uml, 2, 3, 4);
		untel.ajouteEnseignement(uml, 1, 1, 1);
		ServicePrevu s = untel.getEnseignements().get(uml);
		assertEquals(3, s.getVolumeCM());
		assertEquals(4, s.getVolumeTD());
		assertEquals(5, s.getVolumeTP());
		assertSame(untel, s.getEnseignant());
		assertSame(uml, s.getUe());
		assertEquals(1, untel.getEnseignements().size());
	}

	@Test
	public void testAjouteEnseignementUENull() {
		assertThrows(IllegalArgumentException.class,
			() -> untel.ajouteEnseignement(null, 1, 1, 1));
	}

	@Test
	public void testAjouteEnseignementVolumesNegatifs() {
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, -1, 0, 0));
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, -1, 0));
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, 0, -1));
		assertEquals(0, untel.heuresPrevues(), "Aucun enseignement ne doit avoir été ajouté");
	}

	@Test
	public void testEnseignementsLectureSeule() {
		assertThrows(UnsupportedOperationException.class,
			() -> untel.getEnseignements().clear());
	}

	// ---------- enSousService ----------

	@Test
	public void testEnSousService() {
		assertTrue(untel.enSousService(), "Sans service, l'enseignant est en sous-service");
		untel.ajouteEnseignement(uml, 0, 191, 0);
		assertTrue(untel.enSousService(), "191h < 192h");
		untel.ajouteEnseignement(uml, 0, 1, 0);
		assertFalse(untel.enSousService(), "192h n'est pas un sous-service");
	}

	// ---------- ajouteIntervention / resteAPlanifier ----------

	@Test
	public void testResteAPlanifierSansIntervention() {
		untel.ajouteEnseignement(uml, 10, 20, 30);
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.CM),
			"Rien à planifier dans une UE hors service");
	}

	@Test
	public void testAjouteInterventionDecrementeReste() {
		untel.ajouteEnseignement(uml, 10, 20, 30);
		untel.ajouteEnseignement(java, 0, 10, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2));
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 3));
		untel.ajouteIntervention(intervention(java, TypeIntervention.TD, 4));
		assertEquals(15, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM), "Les autres types ne changent pas");
		assertEquals(6, untel.resteAPlanifier(java, TypeIntervention.TD), "Les autres UE ne changent pas");
		assertEquals(3, untel.getInterventionsPlanifiees().size());
	}

	@Test
	public void testAjouteInterventionJusquALaLimite() {
		untel.ajouteEnseignement(uml, 4, 0, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.CM, 2));
		untel.ajouteIntervention(intervention(uml, TypeIntervention.CM, 2));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.CM),
			"On peut planifier exactement le service prévu");
	}

	@Test
	public void testAjouteInterventionDepasseServicePrevu() {
		untel.ajouteEnseignement(uml, 4, 0, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.CM, 3));
		assertThrows(IllegalStateException.class,
			() -> untel.ajouteIntervention(intervention(uml, TypeIntervention.CM, 2)),
			"Le service prévu en CM serait dépassé");
		assertEquals(1, untel.resteAPlanifier(uml, TypeIntervention.CM),
			"L'intervention refusée ne doit pas être comptée");
		assertEquals(1, untel.getInterventionsPlanifiees().size());
	}

	@Test
	public void testAjouteInterventionTypeNonPrevu() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		assertThrows(IllegalStateException.class,
			() -> untel.ajouteIntervention(intervention(uml, TypeIntervention.TP, 1)),
			"Aucun TP prévu dans cette UE");
	}

	@Test
	public void testAjouteInterventionUEHorsService() {
		untel.ajouteEnseignement(uml, 10, 10, 10);
		assertThrows(IllegalArgumentException.class,
			() -> untel.ajouteIntervention(intervention(java, TypeIntervention.TD, 1)));
	}

	@Test
	public void testAjouteInterventionNull() {
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(null));
	}

	@Test
	public void testAjouteInterventionAutreEnseignant() {
		Enseignant autre = new Enseignant("autre", "autre@gmail.com");
		untel.ajouteEnseignement(uml, 10, 10, 10);
		Intervention i = new Intervention(salle, uml, autre, TypeIntervention.TD, new Date(), 2, 10);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(i));
	}

	@Test
	public void testInterventionAnnuleeNonComptee() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		Intervention i = intervention(uml, TypeIntervention.TD, 4);
		untel.ajouteIntervention(i);
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
		i.setAnnulee(true);
		assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.TD),
			"Une intervention annulée libère les heures");
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 4));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testInterventionsLectureSeule() {
		assertThrows(UnsupportedOperationException.class,
			() -> untel.getInterventionsPlanifiees().clear());
	}

	// ---------- Autres classes ----------

	@Test
	public void testIntervention() {
		Date d = new Date(0);
		Intervention i = new Intervention(salle, uml, untel, TypeIntervention.CM, d, 2, 14);
		assertSame(salle, i.getLieu());
		assertSame(uml, i.getMatiere());
		assertSame(untel, i.getIntervenant());
		assertEquals(TypeIntervention.CM, i.getType());
		assertEquals(d, i.getDebut());
		assertEquals(2, i.getDuree());
		assertEquals(14, i.getHeureDebut());
		assertFalse(i.isAnnulee(), "Une intervention n'est pas annulée par défaut");
		Date d2 = new Date(1000);
		i.setDebut(d2);
		i.setHeureDebut(16);
		assertEquals(d2, i.getDebut());
		assertEquals(16, i.getHeureDebut());
	}

	@Test
	public void testInterventionDureeInvalide() {
		assertThrows(IllegalArgumentException.class, () -> intervention(uml, TypeIntervention.TD, 0));
	}

	@Test
	public void testSalle() {
		assertEquals("B12", salle.getIntitule());
		assertEquals(30, salle.getCapacite());
		assertEquals("B12", salle.toString());
	}

	@Test
	public void testUE() {
		UE ue = new UE("Web", 10, 20, 30);
		assertEquals("Web", ue.getIntitule());
		assertEquals(10, ue.getHeuresCM());
		assertEquals(20, ue.getHeuresTD());
		assertEquals(30, ue.getHeuresTP());
		ue.setHeuresCM(1);
		ue.setHeuresTD(2);
		ue.setHeuresTP(3);
		assertEquals(1, ue.getHeuresCM());
		assertEquals(2, ue.getHeuresTD());
		assertEquals(3, ue.getHeuresTP());
		assertEquals("Web", ue.toString());
	}
}
