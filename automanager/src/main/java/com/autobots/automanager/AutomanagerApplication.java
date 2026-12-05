package com.autobots.automanager;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.autobots.automanager.entitades.CredencialUsuarioSenha;
import com.autobots.automanager.entitades.Documento;
import com.autobots.automanager.entitades.Email;
import com.autobots.automanager.entitades.Empresa;
import com.autobots.automanager.entitades.Endereco;
import com.autobots.automanager.entitades.Mercadoria;
import com.autobots.automanager.entitades.Servico;
import com.autobots.automanager.entitades.Telefone;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Veiculo;
import com.autobots.automanager.entitades.Venda;
import com.autobots.automanager.enumeracoes.PerfilUsuario;
import com.autobots.automanager.enumeracoes.TipoDocumento;
import com.autobots.automanager.enumeracoes.TipoVeiculo;
import com.autobots.automanager.repositorios.EmpresaRepositorio;

@SpringBootApplication
public class AutomanagerApplication implements CommandLineRunner {

	@Autowired
	private EmpresaRepositorio repositorioEmpresa;
	@Autowired
	private PasswordEncoder codificador;

	public static void main(String[] args) {
		SpringApplication.run(AutomanagerApplication.class, args);
	}

	// Dados iniciais (baseados no projeto do professor) para testar a API assim que ela subir
	@Override
	public void run(String... args) throws Exception {

		Empresa empresa = new Empresa();
		empresa.setRazaoSocial("Car service toyota ltda");
		empresa.setNomeFantasia("Car service manutenção veicular");
		empresa.setCadastro(new Date());

		Endereco enderecoEmpresa = new Endereco();
		enderecoEmpresa.setEstado("São Paulo");
		enderecoEmpresa.setCidade("São Paulo");
		enderecoEmpresa.setBairro("Centro");
		enderecoEmpresa.setRua("Av. São João");
		enderecoEmpresa.setNumero("00");
		enderecoEmpresa.setCodigoPostal("01035-000");
		empresa.setEndereco(enderecoEmpresa);

		Telefone telefoneEmpresa = new Telefone();
		telefoneEmpresa.setDdd("011");
		telefoneEmpresa.setNumero("986454527");
		empresa.getTelefones().add(telefoneEmpresa);

		// ---- funcionário
		Usuario funcionario = new Usuario();
		funcionario.setNome("Pedro Alcântara de Bragança e Bourbon");
		funcionario.setNomeSocial("Dom Pedro");
		funcionario.getPerfis().add(PerfilUsuario.VENDEDOR);

		Email emailFuncionario = new Email();
		emailFuncionario.setEndereco("a@a.com");
		funcionario.getEmails().add(emailFuncionario);

		Endereco enderecoFuncionario = new Endereco();
		enderecoFuncionario.setEstado("São Paulo");
		enderecoFuncionario.setCidade("São Paulo");
		enderecoFuncionario.setBairro("Jardins");
		enderecoFuncionario.setRua("Av. São Gabriel");
		enderecoFuncionario.setNumero("00");
		enderecoFuncionario.setCodigoPostal("01435-001");
		funcionario.setEndereco(enderecoFuncionario);

		Telefone telefoneFuncionario = new Telefone();
		telefoneFuncionario.setDdd("011");
		telefoneFuncionario.setNumero("9854633728");
		funcionario.getTelefones().add(telefoneFuncionario);

		Documento cpf = new Documento();
		cpf.setDataEmissao(new Date());
		cpf.setNumero("856473819229");
		cpf.setTipo(TipoDocumento.CPF);
		funcionario.getDocumentos().add(cpf);

		CredencialUsuarioSenha credencialFuncionario = new CredencialUsuarioSenha();
		credencialFuncionario.setInativo(false);
		credencialFuncionario.setNomeUsuario("dompedrofuncionario");
		credencialFuncionario.setSenha(codificador.encode("123456"));
		credencialFuncionario.setCriacao(new Date());
		credencialFuncionario.setUltimoAcesso(new Date());
		funcionario.getCredenciais().add(credencialFuncionario);

		empresa.getUsuarios().add(funcionario);

		// ---- fornecedor
		Usuario fornecedor = new Usuario();
		fornecedor.setNome("Componentes varejo de partes automotivas ltda");
		fornecedor.setNomeSocial("Loja do carro, vendas de componentes automotivos");
		fornecedor.getPerfis().add(PerfilUsuario.FORNECEDOR);

		Email emailFornecedor = new Email();
		emailFornecedor.setEndereco("f@f.com");
		fornecedor.getEmails().add(emailFornecedor);

		CredencialUsuarioSenha credencialFornecedor = new CredencialUsuarioSenha();
		credencialFornecedor.setInativo(false);
		credencialFornecedor.setNomeUsuario("dompedrofornecedor");
		credencialFornecedor.setSenha(codificador.encode("123456"));
		credencialFornecedor.setCriacao(new Date());
		credencialFornecedor.setUltimoAcesso(new Date());
		fornecedor.getCredenciais().add(credencialFornecedor);

		Documento cnpj = new Documento();
		cnpj.setDataEmissao(new Date());
		cnpj.setNumero("00014556000100");
		cnpj.setTipo(TipoDocumento.CNPJ);
		fornecedor.getDocumentos().add(cnpj);

		Endereco enderecoFornecedor = new Endereco();
		enderecoFornecedor.setEstado("Rio de Janeiro");
		enderecoFornecedor.setCidade("Rio de Janeiro");
		enderecoFornecedor.setBairro("Centro");
		enderecoFornecedor.setRua("Av. República do chile");
		enderecoFornecedor.setNumero("00");
		enderecoFornecedor.setCodigoPostal("20031-170");
		fornecedor.setEndereco(enderecoFornecedor);

		empresa.getUsuarios().add(fornecedor);

		// ---- mercadorias
		Mercadoria rodaLigaLeve = new Mercadoria();
		rodaLigaLeve.setCadastro(new Date());
		rodaLigaLeve.setFabricao(new Date());
		rodaLigaLeve.setNome("Roda de liga leve modelo toyota etios");
		rodaLigaLeve.setValidade(new Date());
		rodaLigaLeve.setQuantidade(30);
		rodaLigaLeve.setValor(300.0);
		rodaLigaLeve.setDescricao("Roda de liga leve original de fábrica da toyota para modelos do tipo hatch");
		empresa.getMercadorias().add(rodaLigaLeve);
		fornecedor.getMercadorias().add(rodaLigaLeve);

		// ---- cliente
		Usuario cliente = new Usuario();
		cliente.setNome("Pedro Alcântara de Bragança e Bourbon");
		cliente.setNomeSocial("Dom pedro cliente");
		cliente.getPerfis().add(PerfilUsuario.CLIENTE);

		Email emailCliente = new Email();
		emailCliente.setEndereco("c@c.com");
		cliente.getEmails().add(emailCliente);

		Documento cpfCliente = new Documento();
		cpfCliente.setDataEmissao(new Date());
		cpfCliente.setNumero("12584698533");
		cpfCliente.setTipo(TipoDocumento.CPF);
		cliente.getDocumentos().add(cpfCliente);

		CredencialUsuarioSenha credencialCliente = new CredencialUsuarioSenha();
		credencialCliente.setInativo(false);
		credencialCliente.setNomeUsuario("dompedrocliente");
		credencialCliente.setSenha(codificador.encode("123456"));
		credencialCliente.setCriacao(new Date());
		credencialCliente.setUltimoAcesso(new Date());
		cliente.getCredenciais().add(credencialCliente);

		Endereco enderecoCliente = new Endereco();
		enderecoCliente.setEstado("São Paulo");
		enderecoCliente.setCidade("São José dos Campos");
		enderecoCliente.setBairro("Centro");
		enderecoCliente.setRua("Av. Dr. Nelson D'Ávila");
		enderecoCliente.setNumero("00");
		enderecoCliente.setCodigoPostal("12245-070");
		cliente.setEndereco(enderecoCliente);

		Veiculo veiculo = new Veiculo();
		veiculo.setPlaca("ABC-0000");
		veiculo.setModelo("corolla-cross");
		veiculo.setTipo(TipoVeiculo.SUV);
		veiculo.setProprietario(cliente);
		cliente.getVeiculos().add(veiculo);

		empresa.getUsuarios().add(cliente);

		// ---- serviços
		Servico trocaRodas = new Servico();
		trocaRodas.setDescricao("Troca das rodas do carro por novas");
		trocaRodas.setNome("Troca de rodas");
		trocaRodas.setValor(50);

		Servico alinhamento = new Servico();
		alinhamento.setDescricao("Alinhamento das rodas do carro");
		alinhamento.setNome("Alinhamento de rodas");
		alinhamento.setValor(50);

		Servico balanceamento = new Servico();
		balanceamento.setDescricao("Balanceamento das rodas do carro");
		balanceamento.setNome("Balanceamento de rodas");
		balanceamento.setValor(30);

		empresa.getServicos().add(trocaRodas);
		empresa.getServicos().add(alinhamento);
		empresa.getServicos().add(balanceamento);

		// ---- vendas
		Venda venda = new Venda();
		venda.setCadastro(new Date());
		venda.setIdentificacao("1234698745");
		venda.setCliente(cliente);
		venda.setFuncionario(funcionario);
		venda.setVeiculo(veiculo);
		venda.getMercadorias().add(rodaLigaLeve);
		venda.getServicos().add(trocaRodas);
		venda.getServicos().add(alinhamento);
		empresa.getVendas().add(venda);

		// a mesma mercadoria/serviço pode estar em mais de uma venda (ManyToMany)
		Venda venda2 = new Venda();
		venda2.setCadastro(new Date());
		venda2.setIdentificacao("1234698749");
		venda2.setCliente(cliente);
		venda2.setFuncionario(funcionario);
		venda2.setVeiculo(veiculo);
		venda2.getMercadorias().add(rodaLigaLeve);
		venda2.getServicos().add(balanceamento);
		venda2.getServicos().add(alinhamento);
		empresa.getVendas().add(venda2);

		// ---- administrador e gerente (login: admin / gerente, senha 123456)
		empresa.getUsuarios().add(criarUsuario("Administrador do sistema", PerfilUsuario.ADMINISTRADOR, "admin"));
		empresa.getUsuarios().add(criarUsuario("Gerente da loja", PerfilUsuario.GERENTE, "gerente"));

		repositorioEmpresa.save(empresa);
	}

	// usuário mínimo (nome, perfil e credencial) para os testes de login
	private Usuario criarUsuario(String nome, PerfilUsuario perfil, String nomeUsuario) {
		Usuario usuario = new Usuario();
		usuario.setNome(nome);
		usuario.getPerfis().add(perfil);
		CredencialUsuarioSenha credencial = new CredencialUsuarioSenha();
		credencial.setInativo(false);
		credencial.setNomeUsuario(nomeUsuario);
		credencial.setSenha(codificador.encode("123456"));
		credencial.setCriacao(new Date());
		usuario.getCredenciais().add(credencial);
		return usuario;
	}
}
