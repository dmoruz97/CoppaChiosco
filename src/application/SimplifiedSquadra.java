package application;

import java.io.Serializable;

@SuppressWarnings("serial")
public class SimplifiedSquadra implements Serializable {

	private int posizione;
	private String nome;
	private int punti;
	
	public SimplifiedSquadra(int posizione, String nome, int punti) {
		this.posizione = posizione;
		this.nome = nome;
		this.punti = punti;
	}
	
	// Getters
	public int getPosizione() {
		return posizione;
	}
	
	public String getNome() {
		return nome;
	}
	
	public int getPunti() {
		return punti;
	}

	@Override
	public String toString() {
		return "SimplifiedSquadra [posizione=" + posizione + ", nome=" + nome + ", punti=" + punti + "]";
	}
}
