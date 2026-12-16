// Owner: [Hoàng Anh]
import { Suspense } from "react";
import { RegisterForm } from "@/components/auth/RegisterForm";

export const metadata = { title: "Đăng ký" };

export default function RegisterPage() {
  return (
    <Suspense>
      <RegisterForm />
    </Suspense>
  );
}
