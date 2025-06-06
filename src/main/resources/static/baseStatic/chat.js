document.addEventListener('DOMContentLoaded', function() {
    const chatToggle = document.getElementById('chat-toggle');
    const chatContainer = document.getElementById('chat-container');
    const chatClose = document.getElementById('chat-close');
    const messageArea = document.getElementById('message-area');
    const messageInput = document.getElementById('message-input');
    const sendButton = document.getElementById('send-button');

    let stompClient = null;

    // Обработчик открытия/закрытия чата
    chatToggle.addEventListener('click', function(e) {
        e.preventDefault();
        chatContainer.style.display = chatContainer.style.display === 'block' ? 'none' : 'block';

        if (chatContainer.style.display === 'block' && !stompClient) {
            connect();
        }
    });

    chatClose.addEventListener('click', function() {
        chatContainer.style.display = 'none';
    });

    function connect() {

        const socket = new SockJS('http://localhost:8080/ws-chat');
        stompClient = Stomp.over(socket);

        stompClient.connect({}, function(frame) {
            console.log('Connected: ' + frame);

            stompClient.subscribe('/topic/messages', function(message) {
                const msg = JSON.parse(message.body);
                showMessage(`${msg.sender}: ${msg.content}`);
            });
        },function(error) {
            console.error('Connection error: ', error);
        });
    }

    function showMessage(message) {
        const messageElement = document.createElement('div');
        messageElement.textContent = message;
        messageArea.appendChild(messageElement);
    }

    sendButton.addEventListener('click', sendMessage);

    function sendMessage() {
        const messageContent = messageInput.value.trim();
        if (messageContent && stompClient) {
            const chatMessage = {
                content: messageContent,
                sender: 'User' // Можно заменить на имя пользователя
            };
            stompClient.send("/app/chat.send", {}, JSON.stringify(chatMessage));
            messageInput.value = '';
        }
    }
});