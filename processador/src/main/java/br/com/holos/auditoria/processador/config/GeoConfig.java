package br.com.holos.auditoria.processador.config;

import br.com.holos.auditoria.processador.dominio.LocalizadorDeIp;
import br.com.holos.auditoria.processador.dominio.TabelaDeMunicipios;
import br.com.holos.auditoria.processador.saida.LocalizadorMaxMind;
import com.maxmind.db.CHMCache;
import com.maxmind.geoip2.DatabaseReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Configuration
public class GeoConfig  {

    private static final Logger log = LoggerFactory.getLogger(GeoConfig.class);

    @Bean
    LocalizadorDeIp localizadorDeIp(TabelaDeMunicipios municipios,
                                    @Value("${processador.geo.cidade}") String caminhoCidade,
                                    @Value("${processador.geo.asn}") String caminhoAsn,
                                    @Value("${processador.geo.raio-maximo-km}") int raioMaximoKm) {
        File cidade = new File(caminhoCidade);
        File asn = new File(caminhoAsn);

        if (!cidade.isFile() || !asn.isFile()) {
            log.warn("Base de localização não encontrada em {} e {}. Os acessos vão ser gravados sem cidade",
                    caminhoCidade, caminhoAsn);
            return ip -> Optional.empty();
        }
        try {
            DatabaseReader leitorCidade = new DatabaseReader.Builder(cidade)
                    .locales(List.of("pt-BR", "pt", "en")).withCache(new CHMCache()).build();
            DatabaseReader leitorAsn = new DatabaseReader.Builder(asn).withCache(new CHMCache()).build();
            return new LocalizadorMaxMind(leitorCidade, leitorAsn, municipios, raioMaximoKm);
        } catch (IOException e) {
            throw new IllegalStateException("Não consegui abrir a base de localização", e);
        }
    }
}
