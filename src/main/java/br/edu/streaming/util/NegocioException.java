package br.edu.streaming.util;

/** Violação de regra de negócio (lançada pela camada BO). */
public class NegocioException extends Exception {
    public NegocioException(String msg) { super(msg); }
}
