package parter.web;

/** Обработчик запроса. */
public interface Handler {

    Response handle(Request request);
}
