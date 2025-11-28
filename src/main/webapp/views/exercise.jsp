<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="header.jsp">
    <jsp:param name="title" value="${exercise.title}"/>
</jsp:include>

<div class="row">
    <div class="col-md-12">
        <h1>${exercise.title}</h1>
        
        <div class="card mb-4">
            <div class="card-body">
                <h5 class="card-title">Описание</h5>
                <p class="card-text">${exercise.description}</p>
                
                <div class="mb-3">
                    <span class="badge bg-${exercise.difficulty == 'BEGINNER' ? 'success' : exercise.difficulty == 'INTERMEDIATE' ? 'warning' : 'danger'}">
                        ${exercise.difficulty}
                    </span>
                    <span class="badge bg-info">${exercise.category}</span>
                </div>
            </div>
        </div>
        
        <div class="card">
            <div class="card-body">
                <h5 class="card-title">Редактор кода</h5>
                <form id="codeForm">
                    <input type="hidden" id="exerciseId" value="${exercise.id}">
                    <div class="mb-3">
                        <label for="codeEditor" class="form-label">Ваш код:</label>
                        <div id="codeEditor" style="height: 400px; width: 100%; border: 1px solid #ccc; border-radius: 4px;">${exercise.initialCode}</div>
                        <textarea id="code" name="code" style="display: none;">${exercise.initialCode}</textarea>
                    </div>
                    <button type="submit" class="btn btn-primary">Запустить код</button>
                    <button type="button" class="btn btn-secondary" onclick="resetCode()">Сбросить код</button>
                    <button type="button" class="btn btn-info" onclick="showHint()">Подсказка</button>
                    <button type="button" class="btn btn-outline-warning" onclick="showRequirements()">Требования</button>
                </form>
            </div>
        </div>
        
        <div class="card mt-4">
            <div class="card-body">
                <h5 class="card-title">Результат выполнения</h5>
                <div id="output" class="bg-light p-3 rounded" style="min-height: 100px; font-family: 'Courier New', monospace; white-space: pre-wrap;">
                </div>
                <div id="testResult" class="mt-3"></div>
            </div>
        </div>
        
        <div class="card mt-4">
            <div class="card-body">
                <h5 class="card-title">Визуализация потоков</h5>
                <div id="threadVisualization" class="bg-dark p-3 rounded" style="min-height: 200px;">
                    <div class="text-center text-light">
                        <p>Визуализация будет отображаться здесь после выполнения кода</p>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="card mt-4" id="strictStatsCard" style="display: none;">
            <div class="card-body">
                <h5 class="card-title">Анализ распределения работы</h5>
                <div id="strictStats" class="p-3 rounded" style="background: #fff3cd; border: 1px solid #ffeaa7;">
                </div>
            </div>
        </div>
        
        <div id="hintModal" class="modal fade" tabindex="-1">
            <div class="modal-dialog modal-lg">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">Подсказка</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div id="hintContent">
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <div id="requirementsModal" class="modal fade" tabindex="-1">
            <div class="modal-dialog modal-lg">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">Требования к упражнению</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <div id="requirementsContent">
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdnjs.cloudflare.com/ajax/libs/ace/1.4.12/ace.js" type="text/javascript" charset="utf-8"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/ace/1.4.12/ext-language_tools.js" type="text/javascript" charset="utf-8"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/ace/1.4.12/mode-java.js" type="text/javascript" charset="utf-8"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/ace/1.4.12/theme-monokai.js" type="text/javascript" charset="utf-8"></script>

<script>
let editor = null;
let exerciseId = parseInt('${exercise.id}');
let isAceLoaded = false;

function checkAceLoaded() {
    if (typeof ace !== 'undefined' && ace && ace.edit) {
        isAceLoaded = true;
        initializeAceEditor();
    } else {
        setupFallbackEditor();
    }
}

function initializeAceEditor() {
    try {
        editor = ace.edit("codeEditor");
        editor.setTheme("ace/theme/monokai");
        editor.session.setMode("ace/mode/java");
        editor.setOptions({
            enableBasicAutocompletion: true,
            enableSnippets: true,
            enableLiveAutocompletion: true,
            fontSize: "14px",
            showPrintMargin: false
        });
        
        editor.setValue(`${exercise.initialCode}`);
        editor.clearSelection();
    } catch (error) {
        setupFallbackEditor();
    }
}

function setupFallbackEditor() {
    const codeEditorDiv = document.getElementById('codeEditor');
    const initialCode = `${exercise.initialCode}`;
    
    const textarea = document.createElement('textarea');
    textarea.id = 'codeEditor';
    textarea.name = 'codeEditor';
    textarea.className = 'form-control';
    textarea.style.height = '400px';
    textarea.style.fontFamily = 'monospace';
    textarea.style.fontSize = '14px';
    textarea.value = initialCode;
    
    codeEditorDiv.parentNode.replaceChild(textarea, codeEditorDiv);
    
    window.getEditorValue = function() {
        return document.getElementById('codeEditor').value;
    };
    
    window.setEditorValue = function(value) {
        document.getElementById('codeEditor').value = value;
    };
}

document.addEventListener('DOMContentLoaded', function() {
    checkAceLoaded();
    initializeEventListeners();
});

function initializeEventListeners() {
    const codeForm = document.getElementById('codeForm');
    if (codeForm) {
        codeForm.addEventListener('submit', handleCodeExecution);
    }
}

function resetCode() {
    const initialCode = `${exercise.initialCode}`;
    if (isAceLoaded && editor) {
        editor.setValue(initialCode);
        editor.clearSelection();
    } else {
        setEditorValue(initialCode);
    }
}

function showHint() {
    let hint = '';
    
    switch(exerciseId) {
        case 1:
            hint = `
                <h6>Правильное решение для упражнения 1:</h6>
                <pre><code>public class SimpleThreadExercise {
    public static void main(String[] args) throws InterruptedException {
        Thread thread = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                System.out.println(i);
            }
        });
        
        thread.start();
        thread.join();
    }
}</code></pre>
                
                <h6 class="mt-3">Ключевые моменты:</h6>
                <ul>
                    <li>Создайте новый поток с помощью new Thread</li>
                    <li>Вывод чисел должен быть внутри потока</li>
                    <li>Запустите поток с помощью .start()</li>
                    <li>Дождитесь завершения с помощью .join()</li>
                    <li>Вывод в основном потоке не засчитывается</li>
                </ul>
            `;
            break;
        case 2:
            hint = `
                <h6>Правильная структура для упражнения 2:</h6>
                <pre><code>public class SynchronizationExercise {
    private static int counter = 0;
    private static final Object lock = new Object();
    
    public static void main(String[] args) throws InterruptedException {
        Thread thread1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                synchronized (lock) {
                    counter++;
                }
            }
        });
        
        Thread thread2 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                synchronized (lock) {
                    counter++;
                }
            }
        });
        
        thread1.start();
        thread2.start();
        
        thread1.join();
        thread2.join();
        
        System.out.println("Final counter: " + counter);
    }
}</code></pre>
                
                <h6 class="mt-3">Ключевые моменты:</h6>
                <ul>
                    <li>counter++ должен быть внутри synchronized блока</li>
                    <li>synchronized блок должен быть внутри цикла</li>
                    <li>Цикл должен быть внутри потока</li>
                    <li>Оба потока должны иметь одинаковую структуру</li>
                    <li>Не забудьте .start() и .join() для каждого потока</li>
                </ul>
            `;
            break;
        default:
            hint = '<p>Используйте класс Thread или интерфейс Runnable для работы с потоками.</p>';
    }
    
    document.getElementById('hintContent').innerHTML = hint;
    new bootstrap.Modal(document.getElementById('hintModal')).show();
}

function showRequirements() {
    let requirements = '';
    
    switch(exerciseId) {
        case 1:
            requirements = `
                <h6>Упражнение 1: Создание потока</h6>
                
                <h6>Основные требования:</h6>
                <ul>
                    <li>Создайте один поток (new Thread)</li>
                    <li>Вывод чисел 1-5 должен быть внутри потока</li>
                    <li>Запустите поток (.start())</li>
                    <li>Дождитесь завершения потока (.join())</li>
                </ul>
                
                <h6>Что не допускается:</h6>
                <ul>
                    <li>Вывод чисел в основном потоке</li>
                    <li>Отсутствие создания потока</li>
                    <li>Отсутствие запуска потока</li>
                    <li>Пустой поток без вывода</li>
                </ul>
            `;
            break;
        case 2:
            requirements = `
                <h6>Упражнение 2: Синхронизация потоков</h6>
                
                <h6>Основные требования:</h6>
                <ul>
                    <li>Два полностью рабочих потока</li>
                    <li>Запуск обоих потоков (.start())</li>
                    <li>Ожидание завершения обоих потоков (.join())</li>
                </ul>
                
                <h6>Требования к структуре каждого потока:</h6>
                <ul>
                    <li>Цикл с множественными итерациями</li>
                    <li>Synchronized блок внутри цикла</li>
                    <li>Counter++ внутри synchronized блока</li>
                </ul>
            `;
            break;
        default:
            requirements = '<p>Требования к упражнению не определены.</p>';
    }
    
    document.getElementById('requirementsContent').innerHTML = requirements;
    new bootstrap.Modal(document.getElementById('requirementsModal')).show();
}

function renderThreadVisualization(threads) {
    const container = document.getElementById('threadVisualization');
    if (!container) return;
    
    container.innerHTML = '';
    
    if (!threads || threads.length === 0) {
        container.innerHTML = '<div class="text-center text-light"><p>Нет информации о потоках</p></div>';
        return;
    }
    
    const timeline = document.createElement('div');
    timeline.className = 'thread-timeline mb-3';
    timeline.innerHTML = `
        <div class="d-flex justify-content-between text-light small">
            <span>RUNNABLE</span>
            <span>BLOCKED</span>
            <span>WAITING</span>
            <span>TIMED_WAITING</span>
            <span>TERMINATED</span>
        </div>
    `;
    container.appendChild(timeline);
    
    const filteredThreads = threads.filter(thread => {
        const name = thread.name || '';
        return name.startsWith('Thread-') || name === 'main' || name.includes('Thread');
    });
    
    if (filteredThreads.length === 0) {
        container.innerHTML = '<div class="text-center text-light"><p>Пользовательские потоки завершили выполнение</p></div>';
        return;
    }
    
    filteredThreads.forEach(thread => {
        const threadElement = document.createElement('div');
        const stateClass = getThreadStateClass(thread.state);
        const badgeClass = getThreadStateBadgeClass(thread.state);
        
        threadElement.className = `thread-box mb-2 p-2 rounded text-light ${stateClass}`;
        
        let displayName = thread.name || 'Без имени';
        if (displayName === 'main') {
            displayName = 'Основная программа';
        } else if (displayName.startsWith('Thread-')) {
            displayName = 'Пользовательский поток';
        }
        
        threadElement.innerHTML = 
            '<div class="d-flex justify-content-between align-items-center">' +
                '<div>' +
                    '<strong>' + displayName + '</strong>' +
                '</div>' +
                '<span class="badge ' + badgeClass + '">' + (thread.state || 'UNKNOWN') + '</span>' +
            '</div>' +
            '<div class="small mt-1">' + (thread.currentAction || 'Действие не указано') + '</div>';
        container.appendChild(threadElement);
    });
}

function getThreadStateClass(state) {
    const stateClasses = {
        'NEW': 'thread-state-new',
        'RUNNABLE': 'thread-state-runnable',
        'BLOCKED': 'thread-state-blocked',
        'WAITING': 'thread-state-waiting',
        'TIMED_WAITING': 'thread-state-timed_waiting',
        'TERMINATED': 'thread-state-terminated'
    };
    return stateClasses[state] || 'thread-state-new';
}

function getThreadStateBadgeClass(state) {
    const badgeClasses = {
        'RUNNABLE': 'bg-light text-dark',
        'NEW': 'bg-light text-dark',
        'BLOCKED': 'bg-dark text-light',
        'WAITING': 'bg-light text-dark',
        'TIMED_WAITING': 'bg-light text-dark',
        'TERMINATED': 'bg-light text-dark'
    };
    return badgeClasses[state] || 'bg-light text-dark';
}

function handleCodeExecution(e) {
    e.preventDefault();
    
    let code;
    if (isAceLoaded && editor) {
        code = editor.getValue();
    } else {
        code = document.getElementById('codeEditor').value;
    }
    
    document.getElementById('code').value = code;
    
    const output = document.getElementById('output');
    const testResult = document.getElementById('testResult');
    const visualization = document.getElementById('threadVisualization');
    const strictStatsCard = document.getElementById('strictStatsCard');
    
    if (!output || !testResult || !visualization) return;
    
    output.innerHTML = '<div class="text-info">Компиляция и выполнение кода...</div>';
    testResult.innerHTML = '';
    visualization.innerHTML = '<div class="text-info text-center">Анализ потоков...</div>';
    strictStatsCard.style.display = 'none';
    
    fetch('${pageContext.request.contextPath}/execute', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({code: code, exerciseId: exerciseId})
    })
    .then(response => {
        if (!response.ok) throw new Error('HTTP error: ' + response.status);
        return response.json();
    })
    .then(data => {
        if (data.success) {
            if (data.output && data.output.trim() !== '') {
                let formattedOutput = data.output.replace(/</g, '&lt;').replace(/>/g, '&gt;');
                output.innerHTML = '<div style="white-space: pre-wrap; font-family: monospace; background: #f8f9fa; padding: 10px; border-radius: 4px; font-size: 14px; line-height: 1.4;">' + formattedOutput + '</div>';
            } else {
                output.innerHTML = '<div class="text-muted">(нет вывода)</div>';
            }
            
            if (data.threads && data.threads.length > 0) {
                renderThreadVisualization(data.threads);
            } else {
                visualization.innerHTML = '<div class="text-warning text-center">Информация о потоках недоступна</div>';
            }
            
            if (data.passed) {
                testResult.innerHTML = '<div class="alert alert-success">Задание выполнено успешно!</div>';
                saveProgress(true, code);
            } else {
                let message = '';
                let details = '';
                
                if (exerciseId == 2) {
                    if (data.output && data.output.includes('2000')) {
                        message = 'Счетчик корректен, но проблема с распределением работы между потоками';
                        details = 'Убедитесь, что оба потока активно увеличивают счетчик';
                    } else if (!data.output || data.output.trim().length === 0) {
                        message = 'Код не вывел ожидаемый результат';
                        details = 'Проверьте, что используется System.out.println() для вывода результата';
                    } else {
                        message = 'Задание не выполнено';
                        details = 'Проверьте выполнение всех требований';
                    }
                } else if (exerciseId == 1) {
                    message = 'Задание не выполнено';
                    details = 'Убедитесь, что выводятся числа от 1 до 5 в отдельном потоке';
                } else {
                    message = 'Задание не выполнено';
                    details = 'Проверьте вывод программы';
                }
                
                testResult.innerHTML = '<div class="alert alert-warning"><strong>' + message + '</strong><div class="mt-2">' + details + '</div></div>';
                saveProgress(false, code);
            }
        } else {
            let errorMessage = data.error || 'Неизвестная ошибка';
            let userFriendlyMessage = errorMessage;
            
            if (errorMessage.includes('ClassNotFoundException')) {
                userFriendlyMessage = 'Ошибка: не найден основной класс';
            } else if (errorMessage.includes('compilation')) {
                userFriendlyMessage = 'Ошибка компиляции: проверьте синтаксис Java кода';
            } else if (errorMessage.includes('timeout')) {
                userFriendlyMessage = 'Таймаут выполнения: код выполнялся слишком долго';
            } else if (errorMessage.includes('dangerous')) {
                userFriendlyMessage = 'Код содержит запрещенные операции';
            } else if (errorMessage.includes('NoSuchMethod')) {
                userFriendlyMessage = 'Ошибка: метод main не найден';
            }
            
            output.innerHTML = '<div class="text-danger">' + userFriendlyMessage + '</div>';
            if (errorMessage !== userFriendlyMessage) {
                output.innerHTML += '<div class="text-muted small mt-2">Техническая информация: ' + errorMessage + '</div>';
            }
            testResult.innerHTML = '<div class="alert alert-danger">Не удалось выполнить код</div>';
            saveProgress(false, code);
        }
    })
    .catch(error => {
        output.innerHTML = '<div class="text-danger">Ошибка при выполнении запроса: ' + error.message + '</div>';
        testResult.innerHTML = '<div class="alert alert-danger">Ошибка сети или сервера</div>';
    });
}

function saveProgress(completed, code) {
    fetch('${pageContext.request.contextPath}/save-progress', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({exerciseId: exerciseId, completed: completed, code: code})
    })
    .then(response => response.json())
    .then(data => {
        console.log('Прогресс сохранен:', data);
    })
    .catch(error => {
        console.error('Ошибка при сохранении прогресса:', error);
    });
}

if (typeof getEditorValue === 'undefined') {
    window.getEditorValue = function() {
        if (isAceLoaded && editor) return editor.getValue();
        return document.getElementById('codeEditor').value;
    };
}

if (typeof setEditorValue === 'undefined') {
    window.setEditorValue = function(value) {
        if (isAceLoaded && editor) {
            editor.setValue(value);
            editor.clearSelection();
        } else {
            document.getElementById('codeEditor').value = value;
        }
    };
}
</script>

<style>
.thread-box {
    border-left: 4px solid;
    transition: all 0.3s ease;
    margin-bottom: 10px;
    padding: 10px;
    border-radius: 4px;
}

.thread-state-new { background-color: #6c757d; border-left-color: #495057; }
.thread-state-runnable { background-color: #198754; border-left-color: #0f5132; }
.thread-state-blocked { background-color: #ffc107; border-left-color: #ffca2c; color: #000; }
.thread-state-waiting { background-color: #0dcaf0; border-left-color: #0aa2c0; color: #000; }
.thread-state-timed_waiting { background-color: #6f42c1; border-left-color: #5a3592; }
.thread-state-terminated { background-color: #dc3545; border-left-color: #b02a37; }

#codeEditor {
    font-family: 'Courier New', monospace;
    font-size: 14px;
}

textarea.form-control {
    font-family: 'Courier New', monospace;
    font-size: 14px;
    resize: vertical;
}

.thread-timeline {
    padding: 10px;
    background: rgba(255,255,255,0.1);
    border-radius: 5px;
    margin-bottom: 15px;
}

@media (max-width: 768px) {
    #codeEditor { height: 300px !important; }
    .thread-timeline .d-flex { flex-direction: column; gap: 5px; }
}
</style>

<jsp:include page="footer.jsp"/>