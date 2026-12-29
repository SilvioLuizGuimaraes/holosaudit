package br.com.holos.auditoria.processador.saida;

import br.com.holos.auditoria.processador.dominio.Localizacao;
import br.com.holos.auditoria.processador.dominio.LocalizadorDeIp;
import br.com.holos.auditoria.processador.dominio.TabelaDeMunicipios;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import com.maxmind.geoip2.model.AsnResponse;
import com.maxmind.geoip2.model.CityResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.regex.Pattern;

public class LocalizadorMaxMind implements LocalizadorDeIp {

    private static final Logger log = LoggerFactory.getLogger(LocalizadorMaxMind.class);
    private static final Pattern IPV4 = Pattern.compile("[0-9.]{7,15}");

    private final DatabaseReader cidades;
    private final DatabaseReader asns;
    private final TabelaDeMunicipios municipios;
    private final int raioMaximoKm;
    private final String versaoBase;

    public LocalizadorMaxMind(DatabaseReader cidades, DatabaseReader asns,
                              TabelaDeMunicipios municipios, int raioMaximoKm) {
        this.cidades = cidades;
        this.asns = asns;
        this.municipios = municipios;
        this.raioMaximoKm = raioMaximoKm;
        this.versaoBase = cidades.getMetadata().getDatabaseType() + " "
                + cidades.getMetadata().getBuildDate().toInstant().atZone(ZoneOffset.UTC).toLocalDate();
    }

    @Override
    public Optional<Localizacao> de(String ip) {
        if (ip == null || !pareceEndereco(ip)) return Optional.empty();
        InetAddress endereco;
        try {
            endereco = InetAddress.getByName(ip);
        } catch (UnknownHostException e) {
            return Optional.empty();
        }

        try {
            Optional<CityResponse> achou = cidades.tryCity(endereco);
            if (achou.isEmpty()) return Optional.empty();
            CityResponse resposta = achou.get();

            Integer raio = resposta.getLocation().getAccuracyRadius();
            String uf = resposta.getMostSpecificSubdivision().getIsoCode();

            Optional<Municipio> municipio = (raio != null && raio <= raioMaximoKm)
                    ? municipios.procurar(resposta.getCity().getName(), uf)
                    : Optional.empty();

            Integer numeroAsn = null;
            String organizacao = null;
            Optional<AsnResponse> asn = asns.tryAsn(endereco);
            if (asn.isPresent()) {
                Long numero = asn.get().getAutonomousSystemNumber();
                numeroAsn = numero == null ? null : numero.intValue();
                organizacao = asn.get().getAutonomousSystemOrganization();
            }

            return Optional.of(new Localizacao(
                    resposta.getCountry().getIsoCode(),
                    uf,
                    municipio.map(Municipio::getCodigo).orElse(null),
                    municipio.map(Municipio::getNome).orElse(null),
                    decimal(resposta.getLocation().getLatitude()),
                    decimal(resposta.getLocation().getLongitude()),
                    raio, numeroAsn, organizacao, versaoBase));

        } catch (IOException | GeoIp2Exception e) {
            log.debug("Não consegui localizar o IP", e);
            return Optional.empty();
        }
    }

    private static boolean pareceEndereco(String ip) {
        return ip.indexOf(':') >= 0 || IPV4.matcher(ip).matches();
    }

    private static BigDecimal decimal(Double valor) {
        return valor == null ? null : BigDecimal.valueOf(valor).setScale(6, RoundingMode.HALF_UP);
    }
}
