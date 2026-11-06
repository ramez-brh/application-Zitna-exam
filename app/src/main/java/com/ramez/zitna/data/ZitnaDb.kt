package com.ramez.zitna.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.ramez.zitna.util.Dates

/**
 * Base SQLite de la saison : 4 tables reliées.
 * parcelles 1 ── n recoltes   (suppression en cascade)
 * pressages   (passages au moulin)
 * sorties     (ventes, 3oula, dons)
 */
class ZitnaDb(context: Context) : SQLiteOpenHelper(context, NOM, null, VERSION) {

    companion object {
        const val NOM = "zitna.db"
        const val VERSION = 1
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)   // active ON DELETE CASCADE
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE parcelles(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT NOT NULL, variete TEXT, " +
                "arbres INTEGER, lieu TEXT, irriguee INTEGER)"
        )
        db.execSQL(
            "CREATE TABLE recoltes(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "parcelle_id INTEGER NOT NULL REFERENCES parcelles(id) ON DELETE CASCADE, " +
                "date INTEGER, kg REAL, caisses INTEGER, cueilleurs INTEGER, salaire REAL)"
        )
        db.execSQL(
            "CREATE TABLE pressages(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, date INTEGER, huilerie TEXT, " +
                "kg_olives REAL, litres REAL, prix_kg REAL)"
        )
        db.execSQL(
            "CREATE TABLE sorties(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, date INTEGER, type TEXT, " +
                "litres REAL, prix_litre REAL, note TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS recoltes")
        db.execSQL("DROP TABLE IF EXISTS parcelles")
        db.execSQL("DROP TABLE IF EXISTS pressages")
        db.execSQL("DROP TABLE IF EXISTS sorties")
        onCreate(db)
    }

    // ================================================================ parcelles
    fun ajouterParcelle(p: Parcelle): Long =
        writableDatabase.insert("parcelles", null, valeursParcelle(p))

    fun modifierParcelle(p: Parcelle) {
        writableDatabase.update("parcelles", valeursParcelle(p), "id = ?", arrayOf(p.id.toString()))
    }

    fun supprimerParcelle(id: Long) {
        writableDatabase.delete("parcelles", "id = ?", arrayOf(id.toString()))
    }

    private fun valeursParcelle(p: Parcelle) = ContentValues().apply {
        put("nom", p.nom)
        put("variete", p.variete)
        put("arbres", p.arbres)
        put("lieu", p.lieu)
        put("irriguee", if (p.irriguee) 1 else 0)
    }

    fun parcelles(): List<Parcelle> {
        val liste = ArrayList<Parcelle>()
        readableDatabase.rawQuery(
            "SELECT id, nom, variete, arbres, lieu, irriguee FROM parcelles ORDER BY nom", null
        ).use { c ->
            while (c.moveToNext()) {
                liste.add(Parcelle(c.getLong(0), c.getString(1), c.getString(2), c.getInt(3), c.getString(4), c.getInt(5) == 1))
            }
        }
        return liste
    }

    fun parcelle(id: Long): Parcelle? = parcelles().firstOrNull { it.id == id }

    /** Kilos récoltés par parcelle : GROUP BY. */
    fun kgParParcelle(): Map<Long, Double> {
        val map = HashMap<Long, Double>()
        readableDatabase.rawQuery("SELECT parcelle_id, SUM(kg) FROM recoltes GROUP BY parcelle_id", null).use { c ->
            while (c.moveToNext()) map[c.getLong(0)] = c.getDouble(1)
        }
        return map
    }

    // ================================================================ récoltes
    fun ajouterRecolte(r: Recolte): Long {
        val v = ContentValues().apply {
            put("parcelle_id", r.parcelleId)
            put("date", r.date)
            put("kg", r.kg)
            put("caisses", r.caisses)
            put("cueilleurs", r.cueilleurs)
            put("salaire", r.salaire)
        }
        return writableDatabase.insert("recoltes", null, v)
    }

    fun supprimerRecolte(id: Long) {
        writableDatabase.delete("recoltes", "id = ?", arrayOf(id.toString()))
    }

    /** Récoltes (toutes, ou d'une seule parcelle) avec le nom de la parcelle : JOIN. */
    fun recoltes(parcelleId: Long? = null, limite: Int = 500): List<Recolte> {
        val liste = ArrayList<Recolte>()
        val filtre = if (parcelleId != null) "WHERE r.parcelle_id = ? " else ""
        val args = if (parcelleId != null) arrayOf(parcelleId.toString()) else null
        readableDatabase.rawQuery(
            "SELECT r.id, r.parcelle_id, r.date, r.kg, r.caisses, r.cueilleurs, r.salaire, p.nom " +
                "FROM recoltes r JOIN parcelles p ON p.id = r.parcelle_id " + filtre +
                "ORDER BY r.date DESC, r.id DESC LIMIT $limite", args
        ).use { c ->
            while (c.moveToNext()) {
                liste.add(Recolte(c.getLong(0), c.getLong(1), c.getLong(2), c.getDouble(3), c.getInt(4), c.getInt(5), c.getDouble(6), c.getString(7)))
            }
        }
        return liste
    }

    /** Kilos par jour de cueillette (les n derniers jours travaillés), du plus ancien au plus récent. */
    fun kgParJour(n: Int = 7): List<Pair<Long, Double>> {
        val liste = ArrayList<Pair<Long, Double>>()
        readableDatabase.rawQuery(
            "SELECT date, SUM(kg) FROM recoltes GROUP BY date ORDER BY date DESC LIMIT $n", null
        ).use { c ->
            while (c.moveToNext()) liste.add(Pair(c.getLong(0), c.getDouble(1)))
        }
        return liste.reversed()
    }

    // ================================================================ huilerie
    fun ajouterPressage(p: Pressage): Long {
        val v = ContentValues().apply {
            put("date", p.date)
            put("huilerie", p.huilerie)
            put("kg_olives", p.kgOlives)
            put("litres", p.litres)
            put("prix_kg", p.prixKg)
        }
        return writableDatabase.insert("pressages", null, v)
    }

    fun supprimerPressage(id: Long) {
        writableDatabase.delete("pressages", "id = ?", arrayOf(id.toString()))
    }

    fun pressages(): List<Pressage> {
        val liste = ArrayList<Pressage>()
        readableDatabase.rawQuery(
            "SELECT id, date, huilerie, kg_olives, litres, prix_kg FROM pressages ORDER BY date DESC, id DESC", null
        ).use { c ->
            while (c.moveToNext()) {
                liste.add(Pressage(c.getLong(0), c.getLong(1), c.getString(2), c.getDouble(3), c.getDouble(4), c.getDouble(5)))
            }
        }
        return liste
    }

    // ================================================================ sorties
    fun ajouterSortie(s: Sortie): Long {
        val v = ContentValues().apply {
            put("date", s.date)
            put("type", s.type)
            put("litres", s.litres)
            put("prix_litre", s.prixLitre)
            put("note", s.note)
        }
        return writableDatabase.insert("sorties", null, v)
    }

    fun supprimerSortie(id: Long) {
        writableDatabase.delete("sorties", "id = ?", arrayOf(id.toString()))
    }

    fun sorties(): List<Sortie> {
        val liste = ArrayList<Sortie>()
        readableDatabase.rawQuery(
            "SELECT id, date, type, litres, prix_litre, note FROM sorties ORDER BY date DESC, id DESC", null
        ).use { c ->
            while (c.moveToNext()) {
                liste.add(Sortie(c.getLong(0), c.getLong(1), c.getString(2), c.getDouble(3), c.getDouble(4), c.getString(5)))
            }
        }
        return liste
    }

    // ================================================================ bilan
    private fun somme(sql: String): Double =
        readableDatabase.rawQuery(sql, null).use { c -> if (c.moveToFirst()) c.getDouble(0) else 0.0 }

    fun bilan() = Bilan(
        kgRecoltes = somme("SELECT IFNULL(SUM(kg), 0) FROM recoltes"),
        coutCueillette = somme("SELECT IFNULL(SUM(cueilleurs * salaire), 0) FROM recoltes"),
        kgPresses = somme("SELECT IFNULL(SUM(kg_olives), 0) FROM pressages"),
        litresProduits = somme("SELECT IFNULL(SUM(litres), 0) FROM pressages"),
        coutHuilerie = somme("SELECT IFNULL(SUM(kg_olives * prix_kg), 0) FROM pressages"),
        litresSortis = somme("SELECT IFNULL(SUM(litres), 0) FROM sorties"),
        recettes = somme("SELECT IFNULL(SUM(litres * prix_litre), 0) FROM sorties WHERE type = 'VENTE'")
    )

    // ================================================================ saison
    /** Nouvelle saison : on vide toutes les tables (les réglages sont conservés). */
    fun viderSaison() {
        val db = writableDatabase
        db.delete("recoltes", null, null)
        db.delete("parcelles", null, null)
        db.delete("pressages", null, null)
        db.delete("sorties", null, null)
    }

    /** Remplit une saison réaliste pour la démonstration (transaction = tout ou rien). */
    fun chargerExemple(salaire: Double, prixMaasra: Double, prixHuile: Double) {
        viderSaison()
        val db = writableDatabase
        db.beginTransaction()
        try {
            val jnen = ajouterParcelle(Parcelle(nom = "Jnen El Bir", variete = "Chemlali", arbres = 120, lieu = "Sfax, route de Gabès", irriguee = false))
            val henchir = ajouterParcelle(Parcelle(nom = "Henchir Sidi Salah", variete = "Chétoui", arbres = 80, lieu = "Testour, Béja", irriguee = true))
            val oued = ajouterParcelle(Parcelle(nom = "Bord de l'oued", variete = "Oueslati", arbres = 60, lieu = "Siliana", irriguee = false))

            val journees = listOf(
                Triple(jnen, 12, 310.0), Triple(jnen, 11, 285.0), Triple(henchir, 10, 340.0),
                Triple(jnen, 8, 260.0), Triple(henchir, 7, 395.0), Triple(oued, 5, 230.0),
                Triple(henchir, 4, 410.0), Triple(oued, 2, 275.0), Triple(jnen, 1, 300.0)
            )
            for ((parcelle, joursAvant, kg) in journees) {
                val cueilleurs = if (kg > 330) 5 else 4
                ajouterRecolte(Recolte(parcelleId = parcelle, date = Dates.joursAvant(joursAvant), kg = kg,
                    caisses = (kg / 25).toInt(), cueilleurs = cueilleurs, salaire = salaire))
            }
            ajouterPressage(Pressage(date = Dates.joursAvant(9), huilerie = "Huilerie Ben Ammar", kgOlives = 935.0, litres = 187.0, prixKg = prixMaasra))
            ajouterPressage(Pressage(date = Dates.joursAvant(3), huilerie = "Maâsra El Amal", kgOlives = 1035.0, litres = 236.0, prixKg = prixMaasra))

            ajouterSortie(Sortie(date = Dates.joursAvant(8), type = Sortie.AOULA, litres = 60.0, prixLitre = 0.0, note = "3oula de la famille"))
            ajouterSortie(Sortie(date = Dates.joursAvant(6), type = Sortie.VENTE, litres = 140.0, prixLitre = prixHuile, note = "Si Hédi, épicerie du quartier"))
            ajouterSortie(Sortie(date = Dates.joursAvant(2), type = Sortie.DON, litres = 10.0, prixLitre = 0.0, note = "Pour la tante Néjia"))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
