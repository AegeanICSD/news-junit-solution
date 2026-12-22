package gr.aegean.icsd.news;

public record ApiError(int status, String error, String message, String path) {
}
