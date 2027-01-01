<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="pt-br">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Entre em Contato</title>
    <link rel="stylesheet" href="css/contato.css">
</head>
<body>
<header>
    <div class="logo">
        <img src="/img/logo.png" alt="Logo">
    </div>
    <div class="menu">
        <ul>
            <li><a href="/home">Home</a></li>
            <li><a href="/sobre">Sobre</a></li>
            <li><a href="/contact">Contato</a></li>
        </ul>
    </div>
    <div class="user-menu">
        <div class="user-icon">
            <img src="/img/user.png" alt="User Icon">
        </div>
        <span class="logout" onclick="window.location.href='/logout'">
            Logout
        </span>
        <span class="menu-icon" onclick="window.location.href='/booking'">
        Meus Bookings
    </span>
    </div>
</header>
<main>
    <div class="container">
        <div class="form-box">
            <h1>Entre em Contato Conosco</h1>
            <c:if test="${not empty successMessage}"><p role="status" style="color:#1b7f3b;text-align:center;margin:0 0 16px"><c:out value="${successMessage}"/></p></c:if>
            <c:if test="${not empty errorMessage}"><p role="alert" style="color:#c0262d;text-align:center;margin:0 0 16px"><c:out value="${errorMessage}"/></p></c:if>
            <form action="/contact" method="post">
                <input type="text" id="nome" name="nome" placeholder="Digite seu nome" required>
                <input type="tel" id="telefone" name="telefone" placeholder="Digite seu telefone" required>
                <textarea id="comentario" name="comentario" rows="5" placeholder="Escreva aqui..." required></textarea>
                <button type="submit">Enviar</button>
            </form>
        </div>

        <div class="footer">
            <div class="contact-info">
                <img src="img/mail.png" alt="Email">
                <p>emailairplanning@email.com</p>
            </div>
            <div class="contact-info">
                <img src="img/telephone.png" alt="Telefone">
                <p>0800 123 456</p>
            </div>
            <div class="contact-info">
                <img src="img/endereco.png" alt="Endereço">
                <p>Rua Senac Santo Amaro<br>Turma 3ND</p>
            </div>
        </div>
    </div>
</main>
<footer>
    <div class="footer-menu">
        <ul>
            <li><a href="/sobre">Quem somos</a></li>
            <li><a href="/home">Home</a></li>
        </ul>
        <div class="footer-copyright">
            <p>Todos os direitos reservados. Este site ou qualquer parte dele não pode ser reproduzido ou usado de
                forma
                alguma sem autorização expressa, por escrito, do autor ou editor, exceto pelo uso de citações breves
                em uma
                resenha de ebook.</p>
        </div>
    </div>
</footer>
</body>
</html>
