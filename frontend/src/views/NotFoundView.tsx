import { Link } from 'react-router-dom';

export function NotFoundView() {
  return (
    <section aria-labelledby="not-found-title" className="flex flex-col gap-2">
      <h1 id="not-found-title" className="text-xl font-semibold">Página não encontrada</h1>
      <p>O endereço não corresponde a nenhuma tela do catálogo.</p>
      <Link to="/products" className="w-fit font-medium text-brand underline underline-offset-2">
        Ir para Produtos
      </Link>
    </section>
  );
}
