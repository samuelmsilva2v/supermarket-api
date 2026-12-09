package com.example.demo.domain.services.impl;

import java.util.List;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.demo.application.dtos.PaginaResponseDto;
import com.example.demo.application.dtos.ProdutoFiltroRequestDto;
import com.example.demo.application.dtos.ProdutoRequestDto;
import com.example.demo.application.dtos.ProdutoResponseDto;
import com.example.demo.domain.exceptions.ProdutoComEstoqueException;
import com.example.demo.domain.exceptions.ProdutoComNomeDuplicadoException;
import com.example.demo.domain.models.entities.Categoria;
import com.example.demo.domain.models.entities.Produto;
import com.example.demo.domain.services.interfaces.ProdutoDomainService;
import com.example.demo.infrastructure.repositories.CategoriaRepository;
import com.example.demo.infrastructure.repositories.ProdutoRepository;
import com.example.demo.infrastructure.specifications.ProdutoSpecification;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ProdutoDomainServiceImpl implements ProdutoDomainService {

	@Autowired
	private ProdutoRepository produtoRepository;

	@Autowired
	private CategoriaRepository categoriaRepository;

	@Autowired
	private ModelMapper modelMapper;

	@Override
	public ProdutoResponseDto registrarProduto(ProdutoRequestDto request) {

		if (produtoRepository.existsByNome(request.getNome()))
			throw new ProdutoComNomeDuplicadoException(request.getNome());

		var categoria = buscarCategoria(request.getCategoriaId());

		var produto = modelMapper.map(request, Produto.class);
		produto.setId(UUID.randomUUID());
		produto.setCategoria(categoria);

		produtoRepository.save(produto);

		return modelMapper.map(produto, ProdutoResponseDto.class);
	}

	@Override
	public ProdutoResponseDto atualizarProduto(UUID id, ProdutoRequestDto request) {

		if (produtoRepository.existsByNomeAndIdNot(request.getNome(), id))
			throw new ProdutoComNomeDuplicadoException(request.getNome());

		var produto = produtoRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Produto com ID " + id + " não encontrada."));

		var categoria = buscarCategoria(request.getCategoriaId());

		produto.setNome(request.getNome());
		produto.setPreco(request.getPreco());
		produto.setUnidadeMedida(request.getUnidadeMedida());
		produto.setCategoria(categoria);

		produtoRepository.save(produto);

		return modelMapper.map(produto, ProdutoResponseDto.class);
	}

	@Override
	public String excluirProduto(UUID id) {

		var produto = produtoRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Produto com ID " + id + " não encontrada."));

		if (produto.getQuantidade() > 0)
			throw new ProdutoComEstoqueException(produto.getNome(), produto.getQuantidade());

		produtoRepository.deleteById(id);

		return "Produto \"" + produto.getNome() + "\" excluído com sucesso!";
	}

	@Override
	public ProdutoResponseDto consultarProdutoPorId(UUID id) {

		var produto = produtoRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Produto com ID " + id + " não encontrada."));

		return modelMapper.map(produto, ProdutoResponseDto.class);
	}

	@Override
	public List<ProdutoResponseDto> consultarProdutos() {
		return produtoRepository.findAll().stream().map(produto -> modelMapper.map(produto, ProdutoResponseDto.class))
				.toList();
	}

	@Override
	public PaginaResponseDto<ProdutoResponseDto> consultarProdutosPaginado(ProdutoFiltroRequestDto filtro, int pagina,
			int tamanho) {
		var pageable = PageRequest.of(pagina, Math.min(tamanho, PaginaResponseDto.TAMANHO_MAXIMO), Sort.by("nome"));
		var especificacao = ProdutoSpecification.filtrar(filtro);
		var produtosPage = produtoRepository.findAll(especificacao, pageable);
		return new PaginaResponseDto<>(produtosPage.map(produto -> modelMapper.map(produto, ProdutoResponseDto.class)));
	}

	private Categoria buscarCategoria(UUID id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Categoria com ID " + id + " não encontrada."));
	}

}
