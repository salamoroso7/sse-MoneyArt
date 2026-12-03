function loadSlideImages(slide) {
    $(slide).find("img[data-src]").each(function () {
        const image = $(this);
        image.attr("src", image.attr("data-src")).removeAttr("data-src");
    });
}

function activateVisibleCarousel() {
    const carousels = $(".auction-carousel .carousel");
    const visibleCarousel = $(".auction-carousel:visible .carousel");

    carousels.not(visibleCarousel).carousel("pause");
    visibleCarousel.each(function () {
        const carousel = $(this);
        loadSlideImages(carousel.find(".carousel-item.active"));
        carousel.carousel("cycle");
    });
}

$(document).ready(function() {
    $(".youtube-facade").on("click keydown", function (event) {
        if (event.type === "keydown" && event.key !== "Enter" && event.key !== " ") {
            return;
        }
        event.preventDefault();
        const facade = $(this);
        const videoId = facade.attr("data-video-id");
        if (!videoId || facade.find("iframe").length) {
            return;
        }
        facade.attr("aria-label", "Riproduzione video")
            .find(".youtube-facade__poster, .youtube-facade__play").remove();
        $("<iframe>", {
            "class": "embed-responsive-item",
            "src": "https://www.youtube-nocookie.com/embed/" + videoId + "?autoplay=1",
            "title": "Cosa sono gli NFT",
            "allow": "accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture",
            "allowfullscreen": "allowfullscreen"
        }).appendTo(facade);
    });

    const carousels = $(".auction-carousel .carousel");
    carousels.carousel({ interval: 7000, ride: false });
    carousels.on("slide.bs.carousel", function (event) {
        loadSlideImages(event.relatedTarget);
    });
    activateVisibleCarousel();

    let resizeTimer;
    $(window).on("resize", function () {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(activateVisibleCarousel, 150);
    });

    $(".timer").each(function () {

            let countdown = Date.parse($(this).text());
            let element = $(this);

            let x = setInterval(function() {

                // Get todays date and time
                let now = new Date().getTime();
                //console.log(countdown)


                // Find the distance between now an the count down date
                let distance = countdown - now;

                // Time calculations for days, hours, minutes and seconds
                let days = Math.floor(distance / (1000 * 60 * 60 * 24))
                let hours = Math.floor((distance % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
                let minutes = Math.floor((distance % (1000 * 60 * 60)) / (1000 * 60));
                let seconds = Math.floor((distance % (1000 * 60)) / 1000);

                if(days.toString().length == 1) {
                    days = '0' + days;
                }
                if(hours.toString().length == 1) {
                    hours = '0' + hours;
                }
                if(minutes.toString().length == 1) {
                    minutes = '0' + minutes;
                }
                if(seconds.toString().length == 1) {
                    seconds = '0' + seconds;
                }



                //console.log(distance)
                // If the count down is over, write some text
                if (distance < 0) {
                    clearInterval(x);
                    element.html('Scaduta');
                } else {
                    element.html(days + ':' + hours + ':' + minutes + ':' + seconds);
                }
            }, 1000);
        });
});