import java.util.Random;

// Código simples e bem comentado

public class TDE {

    // CLASSE REGISTRO
    static class Registro {
        String codigo;
        Registro(String codigo) {
            this.codigo = codigo;
        }
    }

    // TABELA HASH COM ENCADEAMENTO
    static class Encadeamento {
        Registro[] tabela;
        int[] colisao;
        int tamanho;

        Encadeamento(int tamanho) {
            this.tamanho = tamanho;
            tabela = new Registro[tamanho];
            colisao = new int[tamanho];
        }

        int hash(String codigo) {
            return Math.abs(codigo.hashCode()) % tamanho;
        }

        void inserir(Registro r) {
            int pos = hash(r.codigo);
            if (tabela[pos] == null) {
                tabela[pos] = r;
            } else {
                // Simula lista encadeada contando colisões
                colisao[pos]++;
            }
        }

        boolean buscar(String codigo) {
            int pos = hash(codigo);
            if (tabela[pos] != null && tabela[pos].codigo.equals(codigo)) {
                return true;
            }
            return false;
        }

        int totalColisoes() {
            int soma = 0;
            for (int c : colisao) soma += c;
            return soma;
        }
    }

    // TABELA HASH COM REHASHING LINEAR
    static class Linear {
        Registro[] tabela;
        int tamanho;
        int colisoes = 0;

        Linear(int tamanho) {
            this.tamanho = tamanho;
            tabela = new Registro[tamanho];
        }

        int hash(String codigo) {
            return Math.abs(codigo.hashCode()) % tamanho;
        }

        void inserir(Registro r) {
            int pos = hash(r.codigo);
            while (tabela[pos] != null) {
                colisoes++;
                pos = (pos + 1) % tamanho; // rehash linear
            }
            tabela[pos] = r;
        }

        boolean buscar(String codigo) {
            int pos = hash(codigo);
            int inicio = pos;
            while (tabela[pos] != null) {
                if (tabela[pos].codigo.equals(codigo)) return true;
                pos = (pos + 1) % tamanho;
                if (pos == inicio) break;
            }
            return false;
        }

        int totalColisoes() {
            return colisoes;
        }
    }

    //  TABELA HASH COM REHASHING DUPLO
    static class Duplo {
        Registro[] tabela;
        int tamanho;
        int colisoes = 0;

        Duplo(int tamanho) {
            this.tamanho = tamanho;
            tabela = new Registro[tamanho];
        }

        int hash1(String codigo) {
            return Math.abs(codigo.hashCode()) % tamanho;
        }

        int hash2(String codigo) {
            return 7 - (Math.abs(codigo.hashCode()) % 7);
        }

        void inserir(Registro r) {
            int pos = hash1(r.codigo);
            int step = hash2(r.codigo);
            while (tabela[pos] != null) {
                colisoes++;
                pos = (pos + step) % tamanho;
            }
            tabela[pos] = r;
        }

        boolean buscar(String codigo) {
            int pos = hash1(codigo);
            int step = hash2(codigo);
            int inicio = pos;
            while (tabela[pos] != null) {
                if (tabela[pos].codigo.equals(codigo)) return true;
                pos = (pos + step) % tamanho;
                if (pos == inicio) break;
            }
            return false;
        }

        int totalColisoes() {
            return colisoes;
        }
    }

    // GERADOR DE DADOS
    static String[] gerarDados(int quantidade, long seed) {
        Random r = new Random(seed);
        String[] dados = new String[quantidade];
        for (int i = 0; i < quantidade; i++) {
            int numero = 100000000 + r.nextInt(900000000);
            dados[i] = String.valueOf(numero);
        }
        return dados;
    }

    //  MAIN
    public static void main(String[] args) {

        int[] tamanhos = {1000, 10000, 100000};
        int[] quantidades = {100000, 1000000, 10000000};

        for (int tam : tamanhos) {
            for (int qtd : quantidades) {

                System.out.println("\n=== Tamanho tabela: " + tam + " | Dados: " + qtd + " ===");

                String[] dados = gerarDados(qtd, 123); // seed fixa

                // Encadeamento
                Encadeamento e = new Encadeamento(tam);
                long ini = System.currentTimeMillis();
                for (String d : dados) e.inserir(new Registro(d));
                long fim = System.currentTimeMillis();
                System.out.println("Encadeamento - Tempo inserção: " + (fim - ini) + "ms Colisões: " + e.totalColisoes());

                // Linear
                Linear l = new Linear(tam);
                ini = System.currentTimeMillis();
                for (String d : dados) l.inserir(new Registro(d));
                fim = System.currentTimeMillis();
                System.out.println("Linear - Tempo inserção: " + (fim - ini) + "ms Colisões: " + l.totalColisoes());

                // Duplo
                Duplo du = new Duplo(tam);
                ini = System.currentTimeMillis();
                for (String d : dados) du.inserir(new Registro(d));
                fim = System.currentTimeMillis();
                System.out.println("Duplo - Tempo inserção: " + (fim - ini) + "ms Colisões: " + du.totalColisoes());
            }
        }
    }
}
