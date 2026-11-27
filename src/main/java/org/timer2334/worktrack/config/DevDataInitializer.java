package org.timer2334.worktrack.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.timer2334.worktrack.dto.AssignTicketRequest;
import org.timer2334.worktrack.dto.ChangeTicketStatusRequest;
import org.timer2334.worktrack.dto.CreateCommentRequest;
import org.timer2334.worktrack.dto.CreateTicketRequest;
import org.timer2334.worktrack.dto.TicketResponse;
import org.timer2334.worktrack.model.entity.Equipment;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.EquipmentType;
import org.timer2334.worktrack.model.enums.Role;
import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;
import org.timer2334.worktrack.repository.EquipmentRepository;
import org.timer2334.worktrack.repository.UserRepository;
import org.timer2334.worktrack.service.TicketService;

import java.time.LocalDate;

@Component
@Profile("dev")
public class DevDataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final TicketService ticketService;

    public DevDataInitializer(UserRepository userRepository,
                              EquipmentRepository equipmentRepository,
                              PasswordEncoder passwordEncoder,
                              TicketService ticketService) {
        this.userRepository = userRepository;
        this.equipmentRepository = equipmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.ticketService = ticketService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = createUser("admin", "admin123", "Рзаев Тамерлан", "admin@worktrack.local", "IT Infrastructure", Role.ADMIN);
        User manager = createUser("manager", "manager123", "Елена Волкова", "manager@worktrack.local", "IT Service Desk", Role.MANAGER);
        User engineer1 = createUser("engineer1", "engineer123", "Дмитрий Соколов", "d.sokolov@worktrack.local", "Field Support", Role.ENGINEER);
        User engineer2 = createUser("engineer2", "engineer123", "Игорь Петров", "i.petrov@worktrack.local", "Network Operations", Role.ENGINEER);
        User employee1 = createUser("employee1", "employee123", "Мария Кузнецова", "m.kuznetsova@worktrack.local", "Finance", Role.EMPLOYEE);
        User employee2 = createUser("employee2", "employee123", "Сергей Орлов", "s.orlov@worktrack.local", "Sales", Role.EMPLOYEE);

        Equipment laptop1 = createEquipment("EQ-1001", "Dell Latitude 5540", EquipmentType.LAPTOP, "DL5540-98231", "Office 301", EquipmentStatus.ACTIVE, employee1, LocalDate.of(2024, 3, 15));
        Equipment printer1 = createEquipment("EQ-1002", "HP LaserJet Pro M404dn", EquipmentType.PRINTER, "HPM404-44120", "Floor 3 Corridor", EquipmentStatus.IN_MAINTENANCE, null, LocalDate.of(2023, 6, 10));
        Equipment server1 = createEquipment("EQ-1003", "Dell PowerEdge R750", EquipmentType.SERVER, "PER750-77102", "Server Room A, Rack 2", EquipmentStatus.ACTIVE, admin, LocalDate.of(2023, 1, 20));
        Equipment switch1 = createEquipment("EQ-1004", "Cisco Catalyst 9200L", EquipmentType.NETWORK, "CS9200-11890", "Server Room A, Rack 1", EquipmentStatus.IN_MAINTENANCE, engineer2, LocalDate.of(2022, 11, 5));
        Equipment desktop1 = createEquipment("EQ-1005", "Lenovo ThinkCentre M70q", EquipmentType.COMPUTER, "LTM70Q-66301", "Office 204", EquipmentStatus.ACTIVE, employee2, LocalDate.of(2024, 8, 12));
        Equipment monitor1 = createEquipment("EQ-1006", "LG UltraWide 34WN80C", EquipmentType.PERIPHERAL, "LGUW34-55210", "Office 301", EquipmentStatus.ACTIVE, employee1, LocalDate.of(2024, 2, 1));
        Equipment ups1 = createEquipment("EQ-1007", "APC Smart-UPS 3000VA", EquipmentType.OTHER, "APC3000-33019", "Server Room B", EquipmentStatus.ACTIVE, admin, LocalDate.of(2023, 9, 18));

        TicketResponse t1 = ticketService.createTicket(new CreateTicketRequest(
                "Не печатает сетевой принтер на 3 этаже",
                "При отправке документов на печать появляется ошибка замятия бумаги, хотя лоток пуст.",
                TicketPriority.HIGH,
                printer1.getId()
        ), employee1);
        t1 = ticketService.assignTicket(t1.id(), new AssignTicketRequest(engineer1.getId(), t1.version()), manager);
        t1 = ticketService.changeStatus(t1.id(), new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS, "Выполняется диагностика узла подачи", t1.version()), engineer1);
        ticketService.changeStatus(t1.id(), new ChangeTicketStatusRequest(TicketStatus.WAITING_FOR_PARTS, "Заказан новый ролик захвата бумаги", t1.version()), engineer1);

        TicketResponse t2 = ticketService.createTicket(new CreateTicketRequest(
                "Периодические потери пакетов на коммутаторе",
                "Мониторинг фиксирует потери до 8% пакетов в сегменте 2 этажа в часы пик.",
                TicketPriority.CRITICAL,
                switch1.getId()
        ), employee2);
        t2 = ticketService.assignTicket(t2.id(), new AssignTicketRequest(engineer2.getId(), t2.version()), manager);
        ticketService.changeStatus(t2.id(), new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS, "Проверяем SFP-модули и прошивку", t2.version()), engineer2);

        TicketResponse t3 = ticketService.createTicket(new CreateTicketRequest(
                "Сильный шум кулера и перегрев ноутбука",
                "После 20 минут работы в 1С и Excel ноутбук сильно греется и троттлит.",
                TicketPriority.MEDIUM,
                laptop1.getId()
        ), employee1);
        ticketService.assignTicket(t3.id(), new AssignTicketRequest(engineer1.getId(), t3.version()), manager);

        ticketService.createTicket(new CreateTicketRequest(
                "Мерцает внешний монитор по USB-C",
                "При подключении кабеля USB-C изображение периодически пропадает на 2-3 секунды.",
                TicketPriority.LOW,
                monitor1.getId()
        ), employee1);

        TicketResponse t5 = ticketService.createTicket(new CreateTicketRequest(
                "Плановая замена термопасты и проверка RAID на сервере",
                "Требуется профилактическое обслуживание и диагностика дисков в слотах 3-4.",
                TicketPriority.HIGH,
                server1.getId()
        ), admin);
        t5 = ticketService.assignTicket(t5.id(), new AssignTicketRequest(engineer2.getId(), t5.version()), manager);
        t5 = ticketService.changeStatus(t5.id(), new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS, "Сервер выведен в окно обслуживания", t5.version()), engineer2);
        t5 = ticketService.changeStatus(t5.id(), new ChangeTicketStatusRequest(TicketStatus.RESOLVED, "Профилактика выполнена, массив RAID-10 в норме", t5.version()), engineer2);
        ticketService.addComment(t5.id(), new CreateCommentRequest("Подтверждено в системе мониторинга iDRAC", true), engineer2);

        TicketResponse t6 = ticketService.createTicket(new CreateTicketRequest(
                "Не включается рабочий ПК после отключения электричества",
                "Индикатор питания на блоке мигает, система не стартует.",
                TicketPriority.HIGH,
                desktop1.getId()
        ), employee2);
        t6 = ticketService.assignTicket(t6.id(), new AssignTicketRequest(engineer1.getId(), t6.version()), manager);
        t6 = ticketService.changeStatus(t6.id(), new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS, "Диагностика БП", t6.version()), engineer1);
        t6 = ticketService.changeStatus(t6.id(), new ChangeTicketStatusRequest(TicketStatus.RESOLVED, "Заменён внешний блок питания на 90W", t6.version()), engineer1);
        ticketService.changeStatus(t6.id(), new ChangeTicketStatusRequest(TicketStatus.CLOSED, "Проверено сотрудником, всё работает стабильно", t6.version()), employee2);

        ticketService.createTicket(new CreateTicketRequest(
                "Предупреждение о состоянии батареи ИБП",
                "Панель ИБП в серверной B сообщает о необходимости калибровки аккумуляторов.",
                TicketPriority.MEDIUM,
                ups1.getId()
        ), manager);
    }

    private User createUser(String username,
                            String rawPassword,
                            String fullName,
                            String email,
                            String department,
                            Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setEmail(email);
        user.setDepartment(department);
        user.setRole(role);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    private Equipment createEquipment(String inventoryNumber,
                                      String name,
                                      EquipmentType type,
                                      String serialNumber,
                                      String location,
                                      EquipmentStatus status,
                                      User owner,
                                      LocalDate purchasedAt) {
        Equipment equipment = new Equipment();
        equipment.setInventoryNumber(inventoryNumber);
        equipment.setName(name);
        equipment.setType(type);
        equipment.setSerialNumber(serialNumber);
        equipment.setLocation(location);
        equipment.setStatus(status);
        equipment.setOwner(owner);
        equipment.setPurchasedAt(purchasedAt);
        return equipmentRepository.save(equipment);
    }
}
