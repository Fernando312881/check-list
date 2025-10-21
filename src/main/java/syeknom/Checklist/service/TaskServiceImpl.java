package syeknom.Checklist.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import syeknom.Checklist.dto.TaskCreateDTO;
import syeknom.Checklist.dto.TaskResponseDTO;
import syeknom.Checklist.model.Category;
import syeknom.Checklist.model.Task;
import syeknom.Checklist.model.TaskStatus;
import syeknom.Checklist.repository.CategoryRepository;
import syeknom.Checklist.repository.TaskRepository;

import jakarta.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;

    public TaskServiceImpl(TaskRepository taskRepository, CategoryRepository categoryRepository) {
        this.taskRepository = taskRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public TaskResponseDTO create(TaskCreateDTO dto) {
        Optional<Category> categoryOptional = categoryRepository.findById(dto.getCategoryID());
        if (categoryOptional.isEmpty()) {
            throw new EntityNotFoundException("Categoria não encontrada");
        }

        Task taskEntity = new Task();
        taskEntity.setTitle(dto.getTitle());
        taskEntity.setDescription(dto.getDescription());
        taskEntity.setDueDate(dto.getDueDate());
        taskEntity.setPriority(dto.getPriority());
        taskEntity.setCategory(categoryOptional.get());
        taskEntity.setStatus(TaskStatus.PENDING);

        Task persistedTask = taskRepository.save(taskEntity);
        return toResponse(persistedTask);
    }

    @Override
    public TaskResponseDTO getById(Long id) {
        Optional<Task> taskOptional = taskRepository.findById(id);
        if (taskOptional.isEmpty()) {
            throw new EntityNotFoundException("Tarefa não encontrada");
        }
        return toResponse(taskOptional.get());
    }

    @Override
    public List<TaskResponseDTO> listAll() {
        List<Task> allTasks = taskRepository.findAll();
        List<TaskResponseDTO> responseList = new ArrayList<>();
        for (Task task : allTasks) {
            responseList.add(toResponse(task));
        }
        return responseList;
    }

    @Override
    public TaskResponseDTO update(Long id, TaskCreateDTO dto) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tarefa não encontrada para o ID: " + id));

        Category category = categoryRepository.findById(dto.getCategoryID())
                .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada para o ID: " + dto.getCategoryID()));

        existingTask.setTitle(dto.getTitle());
        existingTask.setDescription(dto.getDescription());
        existingTask.setDueDate(dto.getDueDate());
        existingTask.setPriority(dto.getPriority());
        existingTask.setCategory(category);

        Task updatedTask = taskRepository.save(existingTask);
        return toResponse(updatedTask);
    }

    @Override
    public TaskResponseDTO patchStatus(Long id, TaskStatus status) {
        Task taskToPatch = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tarefa não encontrada"));
        taskToPatch.setStatus(status);
        Task patchedTask = taskRepository.save(taskToPatch);
        return toResponse(patchedTask);
    }

    @Override
    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new EntityNotFoundException("Impossível deletar: Tarefa com ID " + id + " não foi encontrada.");
        }
        taskRepository.deleteById(id);
    }

    @Override
    public List<TaskResponseDTO> findByStatus(TaskStatus status) {
        List<Task> tasksByStatus = taskRepository.findByStatus(status);
        List<TaskResponseDTO> responseList = new ArrayList<>();
        for (Task task : tasksByStatus) {
            responseList.add(toResponse(task));
        }
        return responseList;
    }

    private TaskResponseDTO toResponse(Task task) {
        String categoryName = (task.getCategory() != null) ? task.getCategory().getName() : null;
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getStatus().name(),
                task.getPriority(),
                categoryName
        );
    }
}
