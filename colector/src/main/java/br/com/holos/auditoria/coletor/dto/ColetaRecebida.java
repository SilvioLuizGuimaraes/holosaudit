package br.com.holos.auditoria.coletor.dto;

public record ColetaRecebida(
        String chave,
        String caminho,
        String referencia,
        String idioma
) {
    public boolean temChave() {
        return chave != null && !chave.isBlank();
    }
}