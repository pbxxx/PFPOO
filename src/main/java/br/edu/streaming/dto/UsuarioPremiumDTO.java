package br.edu.streaming.dto;

public class UsuarioPremiumDTO extends UsuarioDTO {
    private boolean offlineHabilitado = true;
    private AssinaturaDTO assinaturaAtiva; // preenchida pelo BO quando necessário

    @Override public boolean podeOuvirOffline() { return offlineHabilitado; }
    @Override public QualidadeAudio getQualidadeMaxima() {
        return assinaturaAtiva != null && assinaturaAtiva.getPlano() != null
                ? assinaturaAtiva.getPlano().getQualidadeAudio() : QualidadeAudio.ALTA;
    }
    @Override public String getTipo() { return "PREMIUM"; }

    public boolean isOfflineHabilitado() { return offlineHabilitado; }
    public void setOfflineHabilitado(boolean v) { this.offlineHabilitado = v; }
    public AssinaturaDTO getAssinaturaAtiva() { return assinaturaAtiva; }
    public void setAssinaturaAtiva(AssinaturaDTO a) { this.assinaturaAtiva = a; }
}
