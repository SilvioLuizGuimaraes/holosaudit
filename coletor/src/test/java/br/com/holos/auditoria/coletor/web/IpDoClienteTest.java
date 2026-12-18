package br.com.holos.auditoria.coletor.web;

import br.com.holos.auditoria.coletor.entrada.IpDoCliente;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class IpDoClienteTest  {

    private static HttpServletRequest requisicao(String daConexao, String encaminhado) {
        InvocationHandler h = (proxy, metodo, args) -> switch (metodo.getName()) {
            case "getRemoteAddr" -> daConexao;
            case "getHeader" -> "X-Forwarded-For".equals(args[0]) ? encaminhado : null;
            case "toString" -> "requisicao de teste";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == args[0];
            default -> null;
        };
        return (HttpServletRequest) Proxy.newProxyInstance(
                IpDoClienteTest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class}, h);
    }

    @Test
    @DisplayName("sem proxy configurado, o cabecalho forjado e ignorado")
    void ignoraCabecalhoForjado() {
        var ip = new IpDoCliente("");
        assertEquals("203.0.113.9", ip.de(requisicao("203.0.113.9", "8.8.8.8")));
    }

    @Test
    @DisplayName("atras de proxy confiavel, le o cliente no inicio da lista")
    void leOClienteAtrasDoProxy() {
        var ip = new IpDoCliente("10.0.0.1, 10.0.0.2");
        assertEquals("198.51.100.5",
                ip.de(requisicao("10.0.0.2", "198.51.100.5, 172.16.0.1, 10.0.0.2")));
    }

    @Test
    @DisplayName("conexao que nao e de proxy nosso nunca e acreditada")
    void conexaoDesconhecidaNaoEAcreditada() {
        var ip = new IpDoCliente("10.0.0.1");
        assertEquals("203.0.113.9", ip.de(requisicao("203.0.113.9", "8.8.8.8")));
    }

    @Test
    @DisplayName("cabecalho ausente, vazio ou gigante cai para o IP da conexao")
    void caiParaAConexao() {
        var ip = new IpDoCliente("10.0.0.1");
        assertEquals("10.0.0.1", ip.de(requisicao("10.0.0.1", null)));
        assertEquals("10.0.0.1", ip.de(requisicao("10.0.0.1", "   ")));
        assertEquals("10.0.0.1", ip.de(requisicao("10.0.0.1", ", 8.8.8.8")));
        assertEquals("10.0.0.1", ip.de(requisicao("10.0.0.1", "x".repeat(200))));
    }

    @Test
    @DisplayName("IPv6 inteiro cabe nos 45 caracteres da coluna")
    void ipv6Cabe() {
        var ip = new IpDoCliente("10.0.0.1");
        var endereco = "2001:0db8:85a3:0000:0000:8a2e:0370:7334";
        assertEquals(endereco, ip.de(requisicao("10.0.0.1", endereco)));
    }
}
