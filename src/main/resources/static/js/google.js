<div id="googleBtn"></div>

<script>
    function handleCredentialResponse(response) {
        console.log("Google Token =>", response.credential);

        fetch("/auth/oauth/google", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ idToken: response.credential })
        })
        .then(res => res.json())
        .then(data => {
            console.log("Response", data);

            if (data.ok) {
                localStorage.setItem("token", data.token);
                window.location.href = "/dashboard";
            } else {
                alert("Google Login Failed");
            }
        });
    }

    window.onload = function () {
        google.accounts.id.initialize({
            client_id: "606421527144-ap1tbqffecjn3t5g74v7rnue1n89586p.apps.googleusercontent.com",
            callback: handleCredentialResponse
        });

        google.accounts.id.renderButton(
            document.getElementById("googleBtn"),
            { theme: "outline", size: "large" }
        );
    }
</script>
