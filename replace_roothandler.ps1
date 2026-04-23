$path = 'src/com/ecommerce/backend/ECommerceServer.java'
$text = Get-Content $path -Raw
$pattern = [regex]::new('private static class RootHandler implements HttpHandler \{.*?\r?\n\s*\}\r?\n\r?\n\s*private static class ProductsHandler implements HttpHandler \{', 'Singleline')
$replacement = @'
    private static class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "Method Not Allowed", "text/plain; charset=UTF-8");
                return;
            }

            String html = Files.readString(Path.of("src/com/ecommerce/backend/ui.html"), StandardCharsets.UTF_8);
            sendResponse(exchange, 200, html, "text/html; charset=UTF-8");
        }
    }

    private static class ProductsHandler implements HttpHandler {
'@

if (-not $pattern.IsMatch($text)) {
    Write-Error 'RootHandler block not found.'
    exit 1
}
$newText = $pattern.Replace($text, $replacement, 1)
Set-Content $path $newText -Encoding utf8
Write-Output 'RootHandler block replaced successfully.'
