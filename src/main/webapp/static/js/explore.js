$(document).ready(function (){
    const auctionPageSize = 24;
    let auctions = [];
    let displayedAuctions = auctionPageSize;

    var hash = location.hash.replace(/^#/, '');  // ^ means starting, meaning only match the first hash
    if(hash === "artists"){
        $("#artisti-tab").tab("show");
    }

    $('#myTabContent').addClass("loading");
    setTimeout(function() {
        $('#myTabContent').removeClass("loading");
    }, 1000);

    $.get(ctx + '/getAuctions', $.param({'action' : 'inCorso'}), function(response) {
        if (!Array.isArray(response)) {
            $('#auction-load-error').prop('hidden', false);
            return;
        }
        auctions = response;
        $('#auction-load-error').prop('hidden', true);
        updateAuctionTimers();
        updateLoadMoreButton();
    }).fail(function() {
        $('#auction-load-error').prop('hidden', false);
    });

    setInterval(updateAuctionTimers, 1000);

    function updateAuctionTimers() {
        $('#container-aste .expiration-timer').each(function() {
            let distance = Number($(this).attr('data-end')) - Date.now();
            if (!Number.isFinite(distance)) {
                return;
            }
            if (distance < 0) {
                $(this).find('.timer').text('Scaduta');
                return;
            }

            let days = Math.floor(distance / (1000 * 60 * 60 * 24));
            let hours = Math.floor((distance % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
            let minutes = Math.floor((distance % (1000 * 60 * 60)) / (1000 * 60));
            let seconds = Math.floor((distance % (1000 * 60)) / 1000);
            const pad = value => String(value).padStart(2, '0');
            $(this).find('.timer').text(
                pad(days) + ':' + pad(hours) + ':' + pad(minutes) + ':' + pad(seconds));
        });
    }

    function auctionCard(asta) {
        const price = asta.partecipazioni.length === 0
            ? 'Nessuna offerta'
            : '€ ' + Number(
                asta.partecipazioni[asta.partecipazioni.length - 1].offerta
            ).toFixed(2).replace('.', ',');
        const $column = $('<div>', {
            class: 'col-12 col-sm-12 col-md-6 col-lg-4 col-xl-3'
        });
        const $card = $('<div>', {class: 'thumb-wrapper'});
        const $image = $('<img>', {
            class: 'img-responsive',
            src: ctx + '/artworkPicture?id=' + encodeURIComponent(asta.opera.id) + '&width=396',
            loading: 'lazy',
            decoding: 'async',
            alt: "Immagine dell'opera"
        });
        const $timer = $('<div>', {
            class: 'expiration-timer',
            id: asta.id,
            'data-end': new Date(asta.dataFine).getTime()
        }).append($('<span>', {class: 'timer'}));
        const $content = $('<div>', {class: 'thumb-content'})
            .append($('<h4>').text(asta.opera.nome))
            .append($timer)
            .append($('<p>', {class: 'item-price'}).text(price))
            .append($('<a>', {
                class: 'btn btn-primary',
                href: ctx + '/getAuction?id=' + encodeURIComponent(asta.id),
                text: "Vai all'asta"
            }));

        $column.append($card.append(
            $('<div>', {class: 'img-box'}).append($image),
            $content
        ));
        return $column;
    }

    function renderNextAuctionPage() {
        const nextAuctions = auctions.slice(
            displayedAuctions, displayedAuctions + auctionPageSize);
        nextAuctions.forEach(asta => $('#container-aste').append(auctionCard(asta)));
        displayedAuctions += nextAuctions.length;
        updateLoadMoreButton();
        updateAuctionTimers();
    }

    function updateLoadMoreButton() {
        $('#load-more-auctions').prop('hidden', displayedAuctions >= auctions.length);
    }

    function showSortedAuctions(response) {
        if (!Array.isArray(response)) {
            $('#auction-load-error').prop('hidden', false);
            return;
        }
        auctions = response;
        $('#auction-load-error').prop('hidden', true);
        displayedAuctions = 0;
        $('#container-aste').empty();
        renderNextAuctionPage();
    }

    $('#load-more-auctions').click(renderNextAuctionPage);

    $('#auctions .dropdown-item').click(function () {
        let text = $(this).find('p').text();
        let icon = $(this).find('i').attr('class')

        $('#auctions .sort-text').html(text);
        $('#auctions .sort-icon').attr('class', icon + ' sort-icon');
        $('#auctions .close-drop').removeClass('invisible');

        if(text == 'Popolarità artista') {
            text = 'Followers'
        }

        if(icon.includes('up')) {
            icon = 'ASC'
        } else {
            icon = 'DESC'
        }

        let parameters = {
            action : 'inCorso',
            criteria : text,
            order : icon
        }

        $.get(ctx + '/getAuctions', $.param(parameters), function(response) {
            showSortedAuctions(response);
        }).fail(function() {
            $('#auction-load-error').prop('hidden', false);
        });
    });

    $('#auctions .close-drop').click(function (){
        $('#auctions .sort-text').html('');
        $('#auctions .sort-icon').attr('class', 'fas fa-sort');
        $('#auctions .close-drop').addClass('invisible');

        $.get(ctx + '/getAuctions', $.param({action : 'inCorso'}), function(response) {
            showSortedAuctions(response);
        }).fail(function() {
            $('#auction-load-error').prop('hidden', false);
        });
    });

    $('#artists .dropdown-item').click(function () {
        let text = $(this).find('p').text();
        let icon = $(this).find('i').attr('class')

        $('#artists .sort-text').html(text);
        $('#artists .sort-icon').attr('class', icon + ' sort-icon');
        $('#artists .close-drop').removeClass('invisible');



        if(icon.includes('up')) {
            icon = 'ASC'
        } else {
            icon = 'DESC'
        }

        let parameters = {
            criteria : 'Followers',
            order : icon
        }

        $.get(ctx + '/getUsers', $.param(parameters), function(response) {
            $('#container-artisti').html('');
            $.each(response, function (index, utente) {
                $('#myTabContent').addClass("loading");
                setTimeout(function() {
                    $('#myTabContent').removeClass("loading");
                }, 500);

                $('#container-artisti').append(
                    `<div class="col-12 col-sm-12 col-md-6 col-lg-4 col-xl-3">` +
                        `<div class="thumb-wrapper">` +
                            `<div class="img-box">` +
                                `<img class="img-responsive img-circle artist-picture" src="` + ctx + `/userPicture?id=` + encodeURIComponent(utente.id) + `" loading="lazy" decoding="async" alt="Foto profilo">` +
                            `</div>` +
                            `<div class="thumb-content">` +
                                `<h4>` + utente.username + `</h4>` +
                                `<div class="followers" id="` + utente.id + `">` +
                                    `<h6 class="mb-0">Followers:</h6>` +
                                    `<p>` + utente.numFollowers + `</p>` +
                                `</div>` +
                                `<a href="` + ctx + `/getUser?id=` + utente.id +`" class="btn btn-primary">Visualizza profilo</a>` +
                            `</div>` +
                        `</div>` +
                    `</div>`
                );
            });
        });
    });

    $('#artists .close-drop').click(function (){
        $('#artists .sort-text').html('');
        $('#artists .sort-icon').attr('class', 'fas fa-sort');
        $('#artists .close-drop').addClass('invisible');

        $.get(ctx + '/getUsers', function(response) {
            $('#container-artisti').html('');
            $.each(response, function (index, utente) {
                $('#myTabContent').addClass("loading");
                setTimeout(function() {
                    $('#myTabContent').removeClass("loading");
                }, 500);

                $('#container-artisti').append(
                    `<div class="col-12 col-sm-12 col-md-6 col-lg-4 col-xl-3">` +
                    `<div class="thumb-wrapper">` +
                    `<div class="img-box">` +
                    `<img class="img-responsive img-circle artist-picture" src="` + ctx + `/userPicture?id=` + encodeURIComponent(utente.id) + `" loading="lazy" decoding="async" alt="Foto profilo">` +
                    `</div>` +
                    `<div class="thumb-content">` +
                    `<h4>` + utente.username + `</h4>` +
                    `<div class="followers" id="` + utente.id + `">` +
                    `<h6 class="mb-0">Followers:</h6>` +
                    `<p>` + utente.numFollowers + `</p>` +
                    `</div>` +
                    `<a href="` + ctx + `/getUser?id=` + utente.id +`" class="btn btn-primary">Visualizza profilo</a>` +
                    `</div>` +
                    `</div>` +
                    `</div>`
                );
            });
        });
    });

});



