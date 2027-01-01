<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<fmt:setLocale value="pt_BR"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Detalhes do Voo</title>
    <link rel="stylesheet" href="../admin/css/detalhes-voos.css">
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
            <li><a href="/admin/dashboard">Dashboard</a></li>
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
        <h1>Detalhes do voo</h1>
        <div class="details">
            <div class="detail-item">
                <strong>Voo</strong>
                <div class="detail-info">
                    <span><c:out value="${flight.origin}"/> - ${flight.destinationCity}, ${flight.destinationCountry}</span>
                </div>
            </div>
            <div class="detail-item">
                <strong>Número do voo</strong>
                <div class="detail-info">
                    <span><c:out value="${flight.flightNumber}"/></span>
                </div>
            </div>
            <div class="detail-item">
                <strong>Horário de partida</strong>
                <div class="detail-info">
                    <span>${flight.departureFormatted}</span>
                </div>
            </div>
            <div class="detail-item">
                <strong>Horário de chegada</strong>
                <div class="detail-info">
                    <span>${flight.arrivalFormatted}</span>
                </div>
            </div>
            <div class="detail-item">
                <strong>Preço</strong>
                <div class="detail-info">
                    <span>R$ <fmt:formatNumber value="${flight.price}" minFractionDigits="2" maxFractionDigits="2"/></span>
                </div>
            </div>
            <div class="detail-item">
                <strong>Assentos disponíveis</strong>
                <div class="detail-info">
                    <span>${availableSeats}</span>
                </div>
            </div>
        </div>
    </main>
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
</body>
</html>
