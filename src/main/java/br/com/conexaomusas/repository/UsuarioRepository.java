package br.com.conexaomusas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conexaomusas.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
