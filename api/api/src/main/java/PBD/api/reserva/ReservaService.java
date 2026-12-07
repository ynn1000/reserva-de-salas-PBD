package PBD.api.reserva;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReservaService {
    private final ReservaRepository repo;

    public ReservaService(ReservaRepository repo) {
        this.repo = repo;
    }

    public Optional<Reserva> findById(Integer id) {
        return repo.findById(id);
    }

    public List<Reserva> findAll() {
        return repo.findAll();
    }

    public Reserva createReserva(ReservaCreateDTO dto) {
        return repo.postReserva(dto);
    }

    public Reserva modifyReserva(Integer id, ReservaCreateDTO dto) {
        return repo.updateReserva(id, dto);
    }

    public Reserva deleteReserva(Integer id) {
        return repo.dropReserva(id);
    }

    public List<ReservaDetalhada> findDetailed() {
        return repo.findDetailed();
    }

    public List<HorarioLivre> findFreeSchedules(Integer idEspaco, LocalDate data) {
        return repo.findFreeSchedules(idEspaco, data);
    }
}
