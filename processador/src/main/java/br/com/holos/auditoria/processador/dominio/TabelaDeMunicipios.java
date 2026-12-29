package br.com.holos.auditoria.processador.dominio;

import br.com.holos.auditoria.processador.saida.Municipio;
import br.com.holos.auditoria.processador.saida.MunicipioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TabelaDeMunicipios {

    private static final Logger log = LoggerFactory.getLogger(TabelaDeMunicipios.class);

    private final Map<String, Municipio> porChave;

    public TabelaDeMunicipios(MunicipioRepository municipios) {
        this.porChave = municipios.findAll().stream()
                .collect(Collectors.toUnmodifiableMap(Municipio::getChaveDeBusca, m -> m));
        log.info("Municípios carregados: {}", porChave.size());
    }

    public Optional<Municipio> procurar(String nomeDaCidade, String uf) {
        if (nomeDaCidade == null || nomeDaCidade.isBlank() || uf == null || uf.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(porChave.get(chave(nomeDaCidade, uf)));
    }

    static String chave(String nome, String uf) {
        String semAcento = Normalizer.normalize(nome, Normalizer.Form.NFKD);
        StringBuilder limpo = new StringBuilder(semAcento.length());
        for (int i = 0; i < semAcento.length(); i++) {
            char c = semAcento.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) continue;
            if (Character.isLetterOrDigit(c) || c == ' ') limpo.append(Character.toLowerCase(c));
        }
        return limpo.toString().trim() + " " + uf.toLowerCase();
    }
}
