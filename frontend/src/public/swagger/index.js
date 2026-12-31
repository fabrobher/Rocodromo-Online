import SwaggerUI from "swagger-ui-react";
import "swagger-ui-react/swagger-ui.css";

export default function SwaggerDocs() {
    return <SwaggerUI url="/v3/api-docs" />;
}
