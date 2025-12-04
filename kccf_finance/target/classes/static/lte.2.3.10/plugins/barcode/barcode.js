 
    Quagga.init({
      inputStream: {
        name: "Live",
        type: "LiveStream",
        target: document.querySelector('#scanner-container'), // Or '#yourElement' (optional)
        constraints: {
          facingMode: "environment" // Or "user" for front camera
        },
      },
      decoder: {
        readers: ["code_128_reader", "ean_reader", "ean_8_reader", "code_39_reader", "upc_reader", "upc_e_reader", "codabar_reader"]
      }
    }, function(err) {
      if (err) {
        console.error(err);
        return;
      }
      Quagga.start();
    });

    Quagga.onDetected(function(data) {
      const code = data.codeResult.code;
      document.getElementById('result').innerText = `Code: ${code}`;
      console.log("Barcode detected:", code);
      Quagga.stop(); // Stop after one successful scan
    });
 