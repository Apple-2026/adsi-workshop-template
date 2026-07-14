import type { NextConfig } from "next";

const isSageMaker = process.env.SAGEMAKER === "1";
const SAGEMAKER_PREFIX = "/codeeditor/default/absports/3000";

const nextConfig: NextConfig = {
  basePath: isSageMaker ? SAGEMAKER_PREFIX : undefined,
  skipTrailingSlashRedirect: isSageMaker || undefined,
  async rewrites() {
    return [
      {
        source: "/api/:path*",
        destination: "http://localhost:8080/api/:path*",
      },
    ];
  },
};

export default nextConfig;
