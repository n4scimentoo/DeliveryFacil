package deliveryfacil.security;

import deliveryfacil.exception.InvalidDataException;
import deliveryfacil.util.Texto;

/** Quem está usando o sistema: um nome e um perfil de acesso. Imutável. */
public final class Usuario {

    private final String nome;
    private final Perfil perfil;

    public Usuario(String nome, Perfil perfil) {
        if (Texto.vazio(nome)) {
            throw new InvalidDataException("O nome do usuário é obrigatório.");
        }
        this.nome = nome.trim();
        this.perfil = perfil;
    }

    public String getNome() {
        return nome;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    /** Verdadeiro se o recurso (pedido, por exemplo) pertence a este usuário. */
    public boolean ehDono(String nomeDoDono) {
        return nomeDoDono != null && nome.equalsIgnoreCase(nomeDoDono.trim());
    }

    @Override
    public String toString() {
        return nome + " (" + perfil.getRotulo() + ")";
    }
}
