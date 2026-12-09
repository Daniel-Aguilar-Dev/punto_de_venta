package mx.edu.utez.service_punto_de_venta.catalogo.service;

import mx.edu.utez.service_punto_de_venta.catalogo.dto.CategoriaActualizacionDTO;
import mx.edu.utez.service_punto_de_venta.catalogo.dto.CategoriaRegistroDTO;
import mx.edu.utez.service_punto_de_venta.catalogo.dto.CategoriaRespuestaDTO;
import mx.edu.utez.service_punto_de_venta.catalogo.entity.Categoria;
import mx.edu.utez.service_punto_de_venta.catalogo.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // Register category
    public CategoriaRespuestaDTO register(CategoriaRegistroDTO dto) {

        if (categoriaRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new IllegalStateException("La categoría ya está registrada");
        }

        Categoria categoria = new Categoria();

        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());
        categoria.setActivo(true);

        categoria = categoriaRepository.save(categoria);

        return toResponse(categoria);
    }

    // Get all categories
    @Transactional(readOnly = true)
    public List<CategoriaRespuestaDTO> getAll() {

        return categoriaRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get category by ID
    @Transactional(readOnly = true)
    public CategoriaRespuestaDTO getById(Long id) {

        Categoria categoria = findCategory(id);

        return toResponse(categoria);
    }

    // Update category
    public CategoriaRespuestaDTO update(Long id, CategoriaActualizacionDTO dto) {

        Categoria categoria = findCategory(id);

        if (!categoria.getNombre().equalsIgnoreCase(dto.getNombre())
                && categoriaRepository.existsByNombreIgnoreCase(dto.getNombre())) {

            throw new IllegalStateException("El nombre de la categoría ya está registrado");
        }

        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());

        categoria = categoriaRepository.save(categoria);

        return toResponse(categoria);
    }

    // Activate or deactivate category
    public CategoriaRespuestaDTO changeStatus(Long id, Boolean activo) {

        Categoria categoria = findCategory(id);

        categoria.setActivo(activo);

        categoria = categoriaRepository.save(categoria);

        return toResponse(categoria);
    }

    // Find category and verify existence
    private Categoria findCategory(Long id) {

        return categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));
    }

    // Convert Entity to DTO
    private CategoriaRespuestaDTO toResponse(Categoria categoria) {
        return new CategoriaRespuestaDTO(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion(),
                categoria.isActivo()
        );
    }
}
