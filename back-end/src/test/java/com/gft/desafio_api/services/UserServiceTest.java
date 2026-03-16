package com.gft.desafio_api.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.gft.desafio_api.exceptions.ResourceNotFoundException;
import com.gft.desafio_api.models.User;
import com.gft.desafio_api.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Sucesso ao encontrar usuário pelo id")
    void findByIdCase1() {
        User newUser = new User();
        newUser.setName("user valido");
        newUser.setEmail("email@valido.com");
        newUser.setPassword("senhaValida123");
        newUser.setEndereco("Rua valida, 123");

        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setName(newUser.getName());
        mockUser.setEmail(newUser.getEmail());
        mockUser.setPassword(newUser.getPassword());
        mockUser.setEndereco(newUser.getEndereco());

        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));

        Optional<User> result = userRepository.findById(1L);

        assertNotNull(result);
        assertEquals("email@valido.com", result.get().getEmail());
    }

    @Test
    @DisplayName("Usuário não encontrado (ResourceNotFoundException)")
    void findByIdCase2() {
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.findById(99L);
        });
    }

    @Test
    @DisplayName("Sucesso ao encontrar usuário pelo email")
    void findByEmailCase1() {
        User newUser = new User();
        newUser.setId(1L);
        newUser.setName("user valido");
        newUser.setEmail("email@valido.com");
        newUser.setPassword("senhaValida123");
        newUser.setEndereco("Rua valida, 123");

        when(userRepository.findByEmail("email@valido.com"))
                .thenReturn(Optional.of(newUser));

        System.out.println("Mock retorno: " + userRepository.findByEmail("email@valido.com"));

        User result = userService.findByEmail("email@valido.com");

        assertNotNull(result);
        assertEquals(newUser, result);
    }

    @Test
    @DisplayName("Usuário não encontrado (ResourceNotFoundException)")
    void findByEmailCase2() {
        String email = "juninho@emaillegal.com";

        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () -> {
            userService.findByEmail(email);
        });

        assertEquals("Usuário não encontrado. Email: " + email, thrown.getMessage());
    }

    @Test
    @DisplayName("Sucesso ao criptografar a senha e criar usuario")
    void createUserCase1() {
        User user = new User();
        user.setEmail("novoEmail@email.com");
        user.setPassword("senhaPlana123");

        String senhaCriptografada = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92sFi0A0SGFqipS2jL8bO";

        when(passwordEncoder.encode("senhaPlana123")).thenReturn(senhaCriptografada);

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = userService.createUser(user);

        assertEquals(senhaCriptografada, savedUser.getPassword());
        assertNotEquals("senhaPlana123", savedUser.getPassword());

        verify(passwordEncoder, times(1)).encode("senhaPlana123");
    }

    @Test
    @DisplayName("Erro por senha nula")
    void createUserCase2() {
        User user = new User();
        user.setName("Arlindo");
        user.setEmail("novoEmail@email.com");
        user.setEndereco("Rua 299");

        when(passwordEncoder.encode(isNull())).thenThrow(new IllegalArgumentException("Requisição inválida"));

        assertEquals(null, user.getPassword());
        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser(user);
        });
        verify(userRepository, never()).save(any(User.class));

    }

    @Test
    @DisplayName("Deve atualizar campos com sucesso e criptografar a senha nova")
    void updateUserCase1() {

        User user = new User();
        user.setId(1L);
        user.setName("user valido");
        user.setEmail("email@valido.com");
        user.setPassword("senhaValida123");
        user.setEndereco("Rua valida, 123");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User newUser = new User();
        newUser.setId(1L);
        newUser.setName("novo usuario valido");
        newUser.setEmail("novo@usuario.com");
        newUser.setPassword("senhaNova123");
        newUser.setEndereco("Rua Nova, 123");
        userService.updateUser(newUser);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        verify(userRepository, times(1)).save(userCaptor.capture());

        User usuarioSalvo = userCaptor.getValue();

        assertEquals(1L, usuarioSalvo.getId());
        assertEquals("novo usuario valido", usuarioSalvo.getName());
        assertEquals("novo@usuario.com", usuarioSalvo.getEmail());
        assertEquals("Rua Nova, 123", usuarioSalvo.getEndereco());
        assertNotEquals("senhaNova123", usuarioSalvo.getPassword());

    }

    @Test
    @DisplayName("Deve retornar ResourceNotFoundException quando o id não existir")
    void updateUserCase2() {
        Long id = 99L;

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        User ghostUser = new User();
        ghostUser.setId(id);
        ghostUser.setName("ghost");

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.updateUser(ghostUser);
        });

        verify(userRepository, never()).save(any(User.class));

    }

    @Test
@DisplayName("Deve atualizar usuário sem alterar a senha se ela for nula")
void updateUserCase3() {
    // --- 1. Arrange (Organizar) ---
    
    // Usuário original no banco com uma senha já criptografada
    User usuarioOriginal = new User();
    usuarioOriginal.setId(1L);
    usuarioOriginal.setName("Nome Antigo");
    usuarioOriginal.setEmail("email@antigo.com");
    usuarioOriginal.setPassword("senhaAntigaCriptografada"); // Senha antiga
    usuarioOriginal.setEndereco("Rua Antiga, 123");

    // Dados novos (sem senha)
    User dadosUpdate = new User();
    dadosUpdate.setId(1L);
    dadosUpdate.setName("Nome Novo");
    dadosUpdate.setEmail("email@novo.com");
    dadosUpdate.setPassword(null); // <-- O PONTO-CHAVE DO TESTE!
    dadosUpdate.setEndereco("Rua Nova, 456");

    // Mock do findById
    when(userRepository.findById(1L)).thenReturn(Optional.of(usuarioOriginal));

    // Mock do save
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

    // --- 2. Act (Agir) ---
    userService.updateUser(dadosUpdate);

    // --- 3. Assert (Verificar) ---
    ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(userCaptor.capture());
    
    User usuarioSalvo = userCaptor.getValue();

    // Verifica se os outros dados foram atualizados
    assertEquals("Nome Novo", usuarioSalvo.getName());
    assertEquals("email@novo.com", usuarioSalvo.getEmail());

    // VERIFICAÇÕES PRINCIPAIS:
    
    // 1. Garante que a senha salva é a ANTIGA
    assertEquals("senhaAntigaCriptografada", usuarioSalvo.getPassword());

    // 2. Garante que o encoder NUNCA foi chamado
    verify(passwordEncoder, never()).encode(anyString());
}

    @Test
    @DisplayName("Deve deletar usuario com sucesso")
    void deleteUserCase1() {

        User newUser = new User();
        newUser.setId(1L);
        newUser.setName("novo usuario valido");
        newUser.setEmail("novo@usuario.com");
        newUser.setPassword("senhaNova123");
        newUser.setEndereco("Rua Nova, 123");

        when(userRepository.findById(newUser.getId())).thenReturn(Optional.of(newUser));

        doNothing().when(userRepository).deleteById(newUser.getId());

        userService.deleteUser(newUser.getId());

        verify(userRepository, times(1)).deleteById(newUser.getId());

    }

    @Test
    @DisplayName("Deve retornar ResourceNotFoundException quando id não existe")
    void deleteUserCase2() {

        Long id = 99L;

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        User ghostUser = new User();
        ghostUser.setId(id);
        ghostUser.setName("ghost");

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.deleteUser(id);
        });

        verify(userRepository, never()).deleteById(anyLong());

    }

}
