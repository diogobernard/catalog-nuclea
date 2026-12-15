import { MongoClient } from 'mongodb';
import { mongoUri } from './env';

const E2E_DATABASE = 'catalog-e2e';
const COLLECTIONS = ['products', 'components', 'systems', 'integrations', 'dictionary'];

// O backend já criou os índices ao subir; esvaziar as coleções os preserva, ao contrário de apagar o banco.
export default async function globalSetup(): Promise<void> {
  const client = new MongoClient(mongoUri);
  try {
    const database = client.db();
    if (database.databaseName !== E2E_DATABASE) {
      throw new Error(`Os E2E só limpam o banco ${E2E_DATABASE}`);
    }
    await Promise.all(COLLECTIONS.map((name) => database.collection(name).deleteMany({})));
  } finally {
    await client.close();
  }
}
