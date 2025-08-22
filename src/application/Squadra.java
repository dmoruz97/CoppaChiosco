package application;

import java.io.Serializable;

@SuppressWarnings("serial")
public class Squadra implements Serializable {

	private int id;
	private String nome;
	private String note;
	private int punti;
	
	// Constructors
	public Squadra(int id, String nome, String note, int punti) {
		this.id = id;
		this.nome = nome;
		this.note = note;
		this.punti = punti;
	}
	
	// Getters
	public int getId() {
		return id;
	}
	
	public String getNome() {
		return nome;
	}
	
	public String getNote() {
		return note;
	}
	
	public int getPunti() {
		return punti;
	}
	
	// Setters
	public void setId(int id) {
		this.id = id;
	}
	
	public void setNome(String nome) {
		this.nome = nome;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public void setPunti(int punti) {
		this.punti = punti;
	}

	@Override
	public String toString() {
		return "Squadra [id=" + id + ", nome=" + nome + ", note=" + note + ", punti=" + punti + "]";
	}
}
