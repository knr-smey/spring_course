# File Upload — Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    participant Browser as Frontend (Browser)
    participant Jwt as JwtInterceptor
    participant Upload as UploadController
    participant FS as Filesystem (uploads/)
    participant Product as ProductController
    participant Static as ResourceHandler (/uploads/**)

    Note over Browser,Upload: Step 1 — Upload the image (requires Bearer token)
    Browser->>Jwt: POST /api/upload (multipart "file") + Authorization: Bearer <token>
    Jwt->>Upload: token valid → forward request
    alt File is empty
        Upload-->>Browser: {status: "Error", message: "File is empty"}
    else Valid file
        Upload->>FS: createDirectories(uploads/)
        Upload->>FS: generate UUID filename (uuid + extension)
        Upload->>FS: copy(file, uploads/<uuid>.<ext>)
        FS-->>Upload: file saved
        Upload-->>Browser: {status: "Success", data: {url: "/uploads/<uuid>.<ext>", filename}}
    end

    Note over Browser,Product: Step 2 — Create product with the returned image URL
    Browser->>Product: POST /api/products {product_name, price, category_id, image: "/uploads/<uuid>.<ext>"}
    Product-->>Browser: {message: "..."} (product saved with image)

    Note over Browser,Static: Step 3 — Load the uploaded image (public, no token)
    Browser->>Static: GET /uploads/<uuid>.<ext>
    Static->>FS: read file from uploads/
    FS-->>Static: image bytes
    Static-->>Browser: image rendered
```

## Flow summary

1. **Upload** — `POST /api/upload` sends a `multipart` file. The `JwtInterceptor` guards `/api/**`, so a valid Bearer token is required. The controller saves the file under `uploads/` with a UUID name and returns the public URL.
2. **Attach to product** — the returned `/uploads/<uuid>.<ext>` URL is stored in the product's `image` field (`ProductRequestDTO.image`).
3. **Serve image** — `WebConfig.addResourceHandlers` maps `/uploads/**` to `file:uploads/`, so browsers can fetch the image directly (no auth).
