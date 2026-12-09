package com.organizacaofinanceira.service;

import com.organizacaofinanceira.dto.UsuarioDTO;
import com.organizacaofinanceira.exception.ConflitoException;
import com.organizacaofinanceira.exception.NaoEncontradoException;
import com.organizacaofinanceira.exception.RegraNegocioException;
import com.organizacaofinanceira.model.Usuario;
import com.organizacaofinanceira.repository.UsuarioRepository;
import com.organizacaofinanceira.util.TextoUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario cadastrar(UsuarioDTO.CadastroRequest r) {
        if (!TextoUtil.cpfValido(r.cpf()))
            throw new RegraNegocioException("CPF inválido.");
        if (!TextoUtil.senhaForte(r.senha()))
            throw new RegraNegocioException("Senha fraca: mínimo 6 caracteres, com letras e números.");

        String email = r.email().trim().toLowerCase();
        String cpf = TextoUtil.somenteDigitos(r.cpf());
        if (repository.existsByEmail(email)) throw new ConflitoException("E-mail já cadastrado.");
        if (repository.existsByCpf(cpf)) throw new ConflitoException("CPF já cadastrado.");

        return repository.save(new Usuario(
                TextoUtil.capitalizarNome(r.nome()), email, cpf, passwordEncoder.encode(r.senha())));
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado."));
    }

    @Transactional
    public Usuario alterarNome(Long id, String novoNome) {
        Usuario u = buscar(id);
        u.setNome(TextoUtil.capitalizarNome(novoNome));   // o JPA detecta a mudança e faz o UPDATE
        return u;
    }
}
