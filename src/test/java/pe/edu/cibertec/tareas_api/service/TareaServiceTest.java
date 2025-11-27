package pe.edu.cibertec.tareas_api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Tarea;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.TareaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks
    private TareaService tareaService;

    private Usuario usuario;
    private Proyecto proyecto;
    private Tarea tarea;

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

        tarea = new Tarea();
        tarea.setId(1L);
        tarea.setTitulo("Tarea Test");
        tarea.setDescripcion("Testeo de tarea test");
        tarea.setPrioridad("ALTA");
        tarea.setEstado("EN_PROGRESO");
        tarea.setProyecto(proyecto);
    }

    @Test
    void listarTodos() {
        when(tareaRepository.findAll()).thenReturn(List.of(tarea));

        List<Tarea> tareas = tareaService.listarTodos();

        assertNotNull(tareas);
        assertEquals(List.of(tarea), tareas);
        verify(tareaRepository, times(1)).findAll();
    }

    @Test
    void crearExitoso() {
        when(proyectoRepository.findById(tarea.getProyecto().getId())).thenReturn(Optional.of(proyecto));
        when(tareaRepository.save(tarea)).thenReturn(tarea);

        Tarea taskSaved = tareaService.crear(tarea);

        assertNotNull(taskSaved);

        verify(tareaRepository, times(1)).save(tarea);
    }

    @Test
    void crearEstadoInvalido() {
        tarea.setEstado("ESTADO_INVALIDO");

        var estadoInvalidoException = assertThrows(RuntimeException.class, () -> tareaService.crear(tarea));

        assertEquals("Estado inválido. Debe ser: PENDIENTE, EN_PROGRESO o COMPLETADA", estadoInvalidoException.getMessage());

        verify(tareaRepository, never()).save(any(Tarea.class));
        verify(proyectoRepository, never()).findById(tarea.getProyecto().getId());
    }

}