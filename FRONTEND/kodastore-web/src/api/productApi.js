import { useState } from "react";
import {
  getProducts,
  createProduct,
  uploadAttachment,
  downloadAttachment,
} from "./api/productApi";

const formatRupiah = (value) =>
  new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0,
  }).format(value);

function App() {
  const [products, setProducts] = useState([]);
  const [name, setName] = useState("");
  const [price, setPrice] = useState("");
  const [stock, setStock] = useState("");
  const [productId, setProductId] = useState("1");
  const [file, setFile] = useState(null);
  const [attachment, setAttachment] = useState(null);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function execute(action) {
    setLoading(true);
    setError("");
    setMessage("");

    try {
      await action();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleGetProducts() {
    await execute(async () => {
      const page = await getProducts(0, 10);
      setProducts(page.items);
      setMessage("Products loaded successfully");
    });
  }

  async function handleCreateProduct(event) {
    event.preventDefault();

    await execute(async () => {
      const result = await createProduct({
        name: name,
        price: Number(price),
        stock: Number(stock),
      });

      setProducts((previous) => [...previous, result.data]);

      setMessage(`Product created. Location: ${result.location}`);

      setName("");
      setPrice("");
      setStock("");
    });
  }

  async function handleUpload(event) {
    event.preventDefault();

    if (!file) {
      setError("Please select a file");
      return;
    }

    await execute(async () => {
      const result = await uploadAttachment(productId, file);

      setAttachment(result);
      setMessage(`Upload successful. File ID: ${result.id}`);
    });
  }

  async function handleDownload() {
    if (!attachment) {
      setError("Upload an attachment first");
      return;
    }

    await execute(async () => {
      const result = await downloadAttachment(
        attachment.productId,
        attachment.id,
      );

      console.log("Content-Disposition:", result.disposition);

      const objectUrl = URL.createObjectURL(result.blob);

      try {
        const link = document.createElement("a");
        link.href = objectUrl;
        link.download = attachment.originalFilename;
        document.body.appendChild(link);
        link.click();
        link.remove();

        setMessage("Download started");
      } finally {
        setTimeout(() => {
          URL.revokeObjectURL(objectUrl);
        }, 1000);
      }
    });
  }

  return (
    <main
      style={{
        maxWidth: 800,
        margin: "32px auto",
        padding: 24,
      }}
    >
      <h1>KodaStore — API Integration</h1>

      <p>Backend: {import.meta.env.VITE_API_BASE_URL}</p>

      {loading && <p>Processing request...</p>}

      {message && <p style={{ color: "green" }}>{message}</p>}

      {error && <p style={{ color: "red" }}>{error}</p>}

      <section>
        <h2>Product List</h2>

        <button onClick={handleGetProducts} disabled={loading}>
          Refresh Products
        </button>

        <table
          border="1"
          cellPadding="8"
          style={{
            width: "100%",
            marginTop: 16,
          }}
        >
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Price</th>
              <th>Available</th>
            </tr>
          </thead>

          <tbody>
            {products.map((product) => (
              <tr key={product.id}>
                <td>{product.id}</td>
                <td>{product.name}</td>
                <td>{formatRupiah(product.price)}</td>
                <td>{product.available ? "Yes" : "No"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <hr />

      <section>
        <h2>Create Product</h2>

        <form onSubmit={handleCreateProduct}>
          <p>
            <label>
              Product Name
              <input
                value={name}
                onChange={(event) => setName(event.target.value)}
                maxLength={120}
                required
              />
            </label>
          </p>

          <p>
            <label>
              Price
              <input
                type="number"
                value={price}
                onChange={(event) => setPrice(event.target.value)}
                min="0.01"
                step="0.01"
                required
              />
            </label>
          </p>

          <p>
            <label>
              Stock
              <input
                type="number"
                value={stock}
                onChange={(event) => setStock(event.target.value)}
                min="0"
                step="1"
                required
              />
            </label>
          </p>

          <button type="submit" disabled={loading}>
            Create Product
          </button>
        </form>
      </section>

      <hr />

      <section>
        <h2>Product Attachment</h2>

        <form onSubmit={handleUpload}>
          <p>
            <label>
              Product ID
              <input
                type="number"
                value={productId}
                onChange={(event) => setProductId(event.target.value)}
                min="1"
                step="1"
                required
              />
            </label>
          </p>

          <p>
            <input
              type="file"
              accept=".jpg,.jpeg,.png,.docx"
              onChange={(event) => setFile(event.target.files?.[0] ?? null)}
              required
            />
          </p>

          <button type="submit" disabled={loading}>
            Upload Attachment
          </button>
        </form>

        {attachment && (
          <div style={{ marginTop: 16 }}>
            <pre>{JSON.stringify(attachment, null, 2)}</pre>

            <button onClick={handleDownload} disabled={loading}>
              Download Attachment
            </button>
          </div>
        )}
      </section>
    </main>
  );
}

export default App;
