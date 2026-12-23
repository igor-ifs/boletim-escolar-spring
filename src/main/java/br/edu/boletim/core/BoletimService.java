package br.edu.boletim.core;

import br.edu.boletim.ports.NotaRepositorio;
import br.edu.boletim.ports.NotificadorEmail;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Regra de negócio principal do boletim.
 *
 */
@Service
public class BoletimService {

    private final NotaRepositorio notaRepositorio;
    private final NotificadorEmail notificadorEmail;
    private final CalculadoraMedia calculadoraMedia;
    private final double notaAprovacao;
    private final double notaRecuperacao;

    @Autowired
    public BoletimService(NotaRepositorio notaRepositorio,
                          NotificadorEmail notificadorEmail,
                          CalculadoraMedia calculadoraMedia,
                          @Value("${boletim.nota-aprovacao:7.0}") double notaAprovacao,
                          @Value("${boletim.nota-recuperacao:5.0}") double notaRecuperacao) {
        this.notaRepositorio = notaRepositorio;
        this.notificadorEmail = notificadorEmail;
        this.calculadoraMedia = calculadoraMedia;
        this.notaAprovacao = notaAprovacao;
        this.notaRecuperacao = notaRecuperacao;
    }

    public void registrarNotas(String aluno, double... notas) {
        if (notas == null || notas.length == 0) {
            throw new IllegalArgumentException("Informe pelo menos uma nota para o aluno: " + aluno);
        }
        notaRepositorio.salvarNotas(aluno, notas);
    }

    public ResultadoBoletim fecharBoletim(String aluno) {
        double[] notas = notaRepositorio.buscarNotas(aluno);

        if (notas == null || notas.length == 0) {
            throw new IllegalStateException("Nenhuma nota encontrada para o aluno: " + aluno);
        }

        double media = calculadoraMedia.calcularMedia(notas);
        StatusAprovacao status = definirStatus(media);

        notificadorEmail.enviarAviso(aluno, media, status);

        return new ResultadoBoletim(aluno, media, status);
    }

    private StatusAprovacao definirStatus(double media) {
        if (media >= notaAprovacao) {
            return StatusAprovacao.APROVADO;
        }
        if (media >= notaRecuperacao) {
            return StatusAprovacao.RECUPERACAO;
        }
        return StatusAprovacao.REPROVADO;
    }
}
