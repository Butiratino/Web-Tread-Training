    </div>
    
    <footer class="bg-dark text-light py-4 mt-5">
        <div class="container">
            <div class="row">
                <div class="col-md-6">
                    <h5>Тренажер Потоков</h5>
                    <p class="mb-0">Интерактивная платформа для освоения многопоточности и параллелизма в Java.</p>
                </div>
                <div class="col-md-6 text-end">
                    <p class="mb-1">&copy; 2025 Тренажер Потоков. Все права защищены.</p>
                    <div class="language-links">
                        <a href="?lang=ru" class="text-light ${sessionScope.lang == 'ru' ? 'fw-bold' : ''}">
                            Русский
                        </a> 
                        | 
                        <a href="?lang=en" class="text-light ${sessionScope.lang == 'en' ? 'fw-bold' : ''}">
                            English
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </footer>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>