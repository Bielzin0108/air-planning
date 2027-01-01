<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<fmt:setLocale value="pt_BR"/>
<!DOCTYPE html>
<html lang="pt-BR">

<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Passagens | Air Planning</title>

    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
    <link rel="stylesheet" href="css/passagens.css">
</head>

<body>

<header>
    <div class="search-bar">
        <div class="search-box">
            <i class="fas fa-search search-icon"></i>
            <input type="text" readonly aria-label="Busca atual" value="<c:out value="${empty param.origem ? 'Qualquer origem' : param.origem} - ${empty param.destino ? 'Qualquer destino' : param.destino}"/>">
        </div>
    </div>


</header>
<div class="pagina-usuario">

    <head>
        <div class="header-content">
            <h1>Voos encontrados</h1>
            <a href="/home">← Nova busca</a>
        </div>
    </head>

    <main class="card-container">
        <c:forEach var="flight" items="${flights}">
            <div class="card">
                <img src="${flight.imageUrl}" alt="">
                <div class="card-content">
                    <h2>${flight.destinationCity}, ${flight.destinationCountry}</h2>
                    <p>Saindo de <c:out value="${flight.origin}"/> • Voo <c:out value="${flight.flightNumber}"/></p>
                    <p>${flight.departureFormatted}</p>
                    <span class="price">R$ <fmt:formatNumber value="${flight.price}" minFractionDigits="2" maxFractionDigits="2"/></span>
                    <p><a href="/checkout?flightId=${flight.id}">Reserve já</a></p>
                </div>
            </div>
        </c:forEach>
        <c:if test="${empty flights}">
            <p>Nenhum voo encontrado para essa busca. <a href="/home">Tentar outra busca</a></p>
        </c:if>
    </main>


    <footer>
        <div class="footer-text">
            <p class="price-text">Preços de passagens aéreas por viajante e nossas estimativas mais baixas se baseiam
                nas
                tarifas mais recentes. Os preços de hotéis são calculados com base no preço mais barato por noite de um
                hotel
                de 4 estrelas para as datas selecionadas.</p>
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
</div>
<div class="footer-menu">
    <ul>
        <li><a href="/sobre">Quem somos</a></li>
        <li><a href="/home">Home</a></li>
    </ul>
    <div class="footer-copyright">
        <p>Todos os direitos reservados. Este site ou qualquer parte dele não pode ser reproduzido ou usado de forma
            alguma sem autorização expressa, por escrito, do autor ou editor, exceto pelo uso de citações breves em uma
            resenha de ebook.</p>
    </div>
</div>
</footer>

</body>

</html>