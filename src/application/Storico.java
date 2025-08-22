package application;

import java.sql.Time;
import java.util.Date;

public class Storico {

	private int id;
	private int idsquadra;
	private int idbevanda;
	private String nomesquadra;
	private String nomebevanda;
	private int quantitabevanda;
	private int puntibevanda;
	private Date giorno;
	private Time ora;
	private int puntiold;
	private int puntinow;
	private boolean fromtot;
	
	public Storico(int id, int idsquadra, int idbevanda, String nomesquadra, String nomebevanda, int quantitabevanda,
			int puntibevanda, Date giorno, Time ora, int puntiold, int puntinow, boolean fromtot) {
		super();
		this.id = id;
		this.idsquadra = idsquadra;
		this.idbevanda = idbevanda;
		this.nomesquadra = nomesquadra;
		this.nomebevanda = nomebevanda;
		this.quantitabevanda = quantitabevanda;
		this.puntibevanda = puntibevanda;
		this.giorno = giorno;
		this.ora = ora;
		this.puntiold = puntiold;
		this.puntinow = puntinow;
		this.fromtot = fromtot;
	}
	
	public Storico(int idsquadra, int idbevanda, String nomesquadra, String nomebevanda, int quantitabevanda,
			int puntibevanda, Date giorno, Time ora, int puntiold, int puntinow, boolean fromtot) {
		super();
		this.idsquadra = idsquadra;
		this.idbevanda = idbevanda;
		this.nomesquadra = nomesquadra;
		this.nomebevanda = nomebevanda;
		this.quantitabevanda = quantitabevanda;
		this.puntibevanda = puntibevanda;
		this.giorno = giorno;
		this.ora = ora;
		this.puntiold = puntiold;
		this.puntinow = puntinow;
		this.fromtot = fromtot;
	}
	
	// GETTERS
	public int getId() {
		return id;
	}
	public int getIdsquadra() {
		return idsquadra;
	}
	public int getIdbevanda() {
		return idbevanda;
	}
	public String getNomesquadra() {
		return nomesquadra;
	}
	public String getNomebevanda() {
		return nomebevanda;
	}
	public int getQuantitabevanda() {
		return quantitabevanda;
	}
	public int getPuntibevanda() {
		return puntibevanda;
	}
	public Date getGiorno() {
		return giorno;
	}
	public Time getOra() {
		return ora;
	}
	public int getPuntiold() {
		return puntiold;
	}
	public int getPuntinow() {
		return puntinow;
	}
	public boolean isFromtot() {
		return fromtot;
	}

	@Override
	public String toString() {
		return "Storico [id=" + id + ", idsquadra=" + idsquadra + ", idbevanda=" + idbevanda + ", nomesquadra=" + nomesquadra
				+ ", nomebevanda=" + nomebevanda + ", quantitabevanda=" + quantitabevanda + ", puntibevanda=" + puntibevanda + ", giorno=" + giorno
				+ ", ora=" + ora + ", puntiold=" + puntiold + ", puntinow=" + puntinow + ", fromtot=" + fromtot + "]";
	}
}
