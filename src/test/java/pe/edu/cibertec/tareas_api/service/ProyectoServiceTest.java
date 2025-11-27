package pe.edu.cibertec.tareas_api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProyectoServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks
    private ProyectoService proyectoService;

    private Usuario usuario;
    private Proyecto proyecto;

    @BeforeEach
    void setup() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("DiegoTest");
        usuario.setEmail("diegotest@gmail.com");
        usuario.setRol("admin");
        usuario.setActivo(true);

        proyecto = new Proyecto();
        proyecto.setId(1L);
        proyecto.setNombre("Proyecto test");
        proyecto.setDescripcion("Testeo de proyecto test");
        proyecto.setFechaInicio(LocalDate.parse("2025-11-26"));
        proyecto.setFechaFin(LocalDate.parse("2025-12-02"));
        proyecto.setActivo(true);
        proyecto.setUsuario(usuario);
    }

    @Test
    void listarTodos() {
        when(proyectoRepository.findAll()).thenReturn(List.of(proyecto));

        List<Proyecto> proyectos = proyectoService.listarTodos();

        assertNotNull(proyectos);
        assertEquals(1, proyectos.size());
        verify(proyectoRepository, times(1)).findAll();
    }

    @Test
    void buscarPorIdExistoso() {
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));

        Optional<Proyecto> optionalProyecto = proyectoService.buscarPorId(1L);

        assertNotEquals(Optional.empty(), optionalProyecto);
        verify(proyectoRepository, times(1)).findById(1L);
    }

    @Test
    void crearExitoso() {
        when(usuarioRepository.findById(proyecto.getUsuario().getId())).thenReturn(Optional.of(usuario));
        when(proyectoRepository.save(any(Proyecto.class))).thenReturn(proyecto);

        Proyecto projectSaved = proyectoService.crear(proyecto);

        assertNotNull(projectSaved);
        verify(proyectoRepository, times(1)).save(proyecto);
    }

    @Test
    void crearFechaInvalida() {
        proyecto.setFechaFin(LocalDate.parse("2025-09-01"));

        var fechaInvalidaExecption = assertThrows(RuntimeException.class, () -> proyectoService.crear(proyecto));

        assertEquals("La fecha de fin debe ser mayor a la fecha de inicio", fechaInvalidaExecption.getMessage());

        verify(proyectoRepository, never()).save(any(Proyecto.class));
        verify(usuarioRepository, never()).findById(proyecto.getUsuario().getId());
    }

}