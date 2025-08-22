package application;

import java.io.Serializable;

@SuppressWarnings("serial")
public class Bevanda implements Serializable {

	private int id;
	private String nome;
	private int punti;
	
	// Constructor
	public Bevanda(int id, String nome, int punti) {
		this.id = id;
		this.nome = nome;
		this.punti = punti;
	}
	
	// Getters
	public int getId() {
		return id;
	}
	
	public String getNome() {
		return nome;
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

	public void setPunti(int punti) {
		this.punti = punti;
	}

	@Override
	public String toString() {
		return "Bevanda [id=" + id + ", nome=" + nome + ", punti=" + punti + "]";
	}
	
}
