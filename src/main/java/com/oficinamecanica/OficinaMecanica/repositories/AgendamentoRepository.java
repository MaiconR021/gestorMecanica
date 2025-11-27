package com.oficinamecanica.OficinaMecanica.repositories;

import com.oficinamecanica.OficinaMecanica.enums.StatusAgendamento;
import com.oficinamecanica.OficinaMecanica.models.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Integer> {

    // Listar agendamentos por status
    List<Agendamento> findByStatus(StatusAgendamento status);

    // Listar agendamentos de um mecânico
    List<Agendamento> findByMecanico_CdUsuario(Integer cdUsuario);

    // Listar agendamentos de um cliente
    List<Agendamento> findByCliente_CdCliente(Integer cdCliente);

    // Listar agendamentos de um veículo
    List<Agendamento> findByVeiculo_CdVeiculo(Integer cdVeiculo);

    // Listar agendamentos futuros com filtro de status
    @Query("""
        SELECT a 
        FROM Agendamento a 
        WHERE a.dataAgendamento >= :dataAtual 
          AND a.status = :status
    """)
    List<Agendamento> findAgendamentosFuturos(@Param("dataAtual") LocalDateTime dataAtual,
                                              @Param("status") StatusAgendamento status);

    // Verificar disponibilidade do mecânico em determinado horário
    @Query("""
        SELECT COUNT(a) > 0
        FROM Agendamento a
        WHERE a.mecanico.cdUsuario = :cdUsuario
          AND a.dataAgendamento = :dataAgendamento
          AND a.status = 'AGENDADO'
    """)
    boolean existsAgendamentoNoHorario(@Param("cdUsuario") Integer cdUsuario,
                                       @Param("dataAgendamento") LocalDateTime dataAgendamento);

    // Listar agendamentos futuros (sem filtro de status)
    @Query("""
        SELECT a 
        FROM Agendamento a 
        WHERE a.dataAgendamento >= :dataAtual 
          AND a.status = 'AGENDADO'
    """)
    List<Agendamento> findAgendamentosFuturos(@Param("dataAtual") LocalDateTime dataAtual);

    // Listar agendamentos do mecânico em um período
    @Query("""
        SELECT a 
        FROM Agendamento a 
        WHERE a.mecanico.cdUsuario = :cdUsuario
          AND a.dataAgendamento BETWEEN :dataInicio AND :dataFim
    """)
    List<Agendamento> findAgendamentosMecanicoNoPeriodo(
            @Param("cdUsuario") Integer cdUsuario,
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim);

    // Listar agendamentos do dia para um mecânico
    @Query("""
        SELECT a 
        FROM Agendamento a 
        WHERE a.mecanico.cdUsuario = :cdUsuario
          AND DATE(a.dataAgendamento) = DATE(:data)
          AND a.status = 'AGENDADO'
    """)
    List<Agendamento> findAgendamentosDoDia(
            @Param("cdUsuario") Integer cdUsuario,
            @Param("data") LocalDateTime data);
}
