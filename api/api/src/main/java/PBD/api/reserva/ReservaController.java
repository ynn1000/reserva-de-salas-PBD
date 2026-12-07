package PBD.api.reserva;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/reserva")
public class ReservaController {
    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Reserva> getAll() {
        return service.findAll();
    }

    @GetMapping("/detalhadas")
    public List<ReservaDetalhada> getDetailed() {
        return service.findDetailed();
    }

    @GetMapping("/livres/{idEspaco}")
    public List<HorarioLivre> getFreeSchedules(
            @PathVariable Integer idEspaco,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        return service.findFreeSchedules(idEspaco, data);
    }

    @GetMapping("/{id}")
    public Optional<Reserva> getReserva(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    public Reserva createReserva(@RequestBody ReservaCreateDTO dto) {
        return service.createReserva(dto);
    }

    @PatchMapping("/{id}")
    public Reserva modifyReserva(@PathVariable Integer id, @RequestBody ReservaCreateDTO dto) {
        return service.modifyReserva(id, dto);
    }

    @DeleteMapping("/{id}")
    public Reserva deleteReserva(@PathVariable Integer id) {
        return service.deleteReserva(id);
    }
}
