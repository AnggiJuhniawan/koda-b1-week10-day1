import { useState } from "react";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;
const App = () => {
  const [product, setProduct] = useState(null);
  const [error, setError] = useState("");

  async function getProduct() {
    setError("");
    setProduct(null);

    try {
      const response = await fetch(`${API_BASE_URL}/products/1`);
      if (!response.ok) throw new Error(`HTTP Error ${response.status}`);

      const data = await response.json();
      setProduct(data);
    } catch (err) {
      setError(err.message);
    }
  }
  return (
    <main className="p-4">
      <h1>KodaStore</h1>
      <button onClick={getProduct}>Get Product</button>
      {error && <p className="text-red-500">{error}</p>}

      {product && <pre>{JSON.stringify(product, null, 2)}</pre>}
    </main>
  );
};

export default App;
