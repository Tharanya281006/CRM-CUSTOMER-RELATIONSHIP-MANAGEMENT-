$(document).ready(function(){
    $("#widgets").sortable({
        handle: "h3",
        update: function(event, ui){
            console.log("Widget order updated");
            // Here you can send the order to backend or save in session/localStorage
        }
    });
    $(".widget").css({
        border: "1px solid #ccc",
        padding: "10px",
        margin: "10px",
        width: "200px",
        display: "inline-block",
        verticalAlign: "top",
        backgroundColor: "#f9f9f9"
    });
});
