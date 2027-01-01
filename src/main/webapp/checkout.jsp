<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<fmt:setLocale value="pt_BR"/>
<%--
  Created by IntelliJ IDEA.
  User: pedro
  Date: 11/28/2024
  Time: 5:08 PM
  To change this template use File | Settings | File Templates.
--%>
<html>
<link rel="stylesheet" href="css/checkout.css">
<head>
    <title>Checkout</title></head>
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
<div class="checkout-container">
    <div class="checkout-header">
        <a href="/home" class="back-button">← Voltar</a>

        <h1>Checkout</h1>
        <c:if test="${not empty successMessage}"><p role="status" style="color:#1b7f3b;text-align:center;margin:0 0 16px"><c:out value="${successMessage}"/></p></c:if>
        <c:if test="${not empty errorMessage}"><p role="alert" style="color:#c0262d;text-align:center;margin:0 0 16px"><c:out value="${errorMessage}"/></p></c:if>
    </div>

    <div class="checkout-content">
        <div class="flight-summary">
            <h2>Resumo do Voo</h2>
            <p><strong>Número do Voo:</strong> ${flight.flightNumber}</p>
            <p><strong>Origem:</strong> <c:out value="${flight.origin}"/></p>
            <p><strong>Destino:</strong> ${flight.destinationCity}, ${flight.destinationCountry}</p>
            <p><strong>Partida:</strong> ${flight.departureFormatted}</p>
            <p><strong>Chegada:</strong> ${flight.arrivalFormatted}</p>
            <p><strong>Preço:</strong> R$ <fmt:formatNumber value="${flight.price}" minFractionDigits="2" maxFractionDigits="2"/></p>
        </div>

        <div class="passenger-form">
            <h2>Detalhes do Passageiro</h2>
            <form action="/checkout?flightId=${flight.id}" method="post">
                <label>Nome Completo:</label>
                <input type="text" value="<c:out value='${customer.name}'/>" readonly>

                <label>Telefone:</label>
                <input type="tel" value="<c:out value='${customer.phone}'/>" readonly>

                <label>E-mail:</label>
                <input type="email" value="<c:out value='${customer.email}'/>" readonly>

                <label>CPF:</label>
                <input type="text" value="<c:out value='${customer.document}'/>" readonly>

                <div class="form-group">
                    <label for="seatSelected">Assento</label>
                    <select id="seatSelected" name="seatId" class="input-container" required>
                        <c:forEach var="seat" items="${seats}">
                            <option value="${seat.id}">
                                    Assento ${seat.seatNumber}
                            </option>
                        </c:forEach>
                    </select>
                </div>


                <div class="payment-details">
                    <h2>Pagamento</h2>
                    <p>Preço: R$ <fmt:formatNumber value="${flight.price}" minFractionDigits="2" maxFractionDigits="2"/></p>
                    <p>Taxas: R$ 20,00</p>
                    <p><strong>Total:</strong> R$ <fmt:formatNumber value="${flight.price + 20}" minFractionDigits="2" maxFractionDigits="2"/></p>
                    <button type="submit" class="confirm-button">Confirmar e Pagar</button>
                </div>
            </form>
            <div class="info-message">
                <span class="info-icon">ℹ️</span>
                <p>Os dados do passageiro foram preenchidos no momento da criação da conta na Air-Planning e não podem
                    ser alterados. Caso queira atualizá-los, entre em contato com um dos nossos administradores.</p>
            </div>
        </div>
        
    </div>
</div>
<footer>
    <div class="footer-text">
        <p class="price-text">Preços de passagens aéreas por viajante e nossas estimativas mais baixas se baseiam
            nas
            tarifas mais recentes. Os preços de hotéis são calculados com base no preço mais barato por noite de um
            hotel
            de 4 estrelas para as datas selecionadas.</p> <br/>
        <p>Estas são as estimativas de preço mais baixas para passagens aéreas da classe Econômica para um viajante.
            Os
            preços são baseados nas tarifas mais recentes. Aviso de isenção de responsabilidade: alguns desses
            filtros são
            uma tecnologia experimental derivada do ChatGPT. Algumas respostas podem não ser verificadas ou
            confiáveis.
            Esta ferramenta se destina apenas para inspiração de viagem. Os viajantes devem consultar as orientações
            do
            governo ao planejar uma viagem.</p>
    </div>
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
