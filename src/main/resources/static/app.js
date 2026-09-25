const API = {
    categories: "/api/categories",
    tasks: "/api/tasks"
};


// ==================================================
// DOM
// ==================================================

const categoryForm =
    document.getElementById("category-form");

const categoryNameInput =
    document.getElementById("category-name");

const categorySubmitButton =
    document.getElementById("category-submit-button");

const categoryCancelButton =
    document.getElementById("category-cancel-button");

const categoriesContainer =
    document.getElementById("categories");


const taskForm =
    document.getElementById("task-form");

const taskFormTitle =
    document.getElementById("task-form-title");

const taskTitleInput =
    document.getElementById("task-title");

const taskDescriptionInput =
    document.getElementById("task-description");

const taskCategorySelect =
    document.getElementById("task-category");

const taskCompletedInput =
    document.getElementById("task-completed");

const taskSubmitButton =
    document.getElementById("task-submit-button");

const taskCancelButton =
    document.getElementById("task-cancel-button");

const tasksContainer =
    document.getElementById("tasks");

const taskCount =
    document.getElementById("task-count");

const toast =
    document.getElementById("toast");


// ==================================================
// STATE
// ==================================================

let categories = [];

let editingCategoryId = null;
let editingTaskId = null;


// ==================================================
// API
// ==================================================

async function request(url, options = {}) {

    const response = await fetch(url, options);

    if (!response.ok) {

        let message = "Request failed";

        try {
            const error = await response.json();

            message =
                error.message ??
                message;

        } catch (_) {
        }

        throw new Error(message);
    }

    if (response.status === 204) {
        return null;
    }

    return await response.json();
}


// ==================================================
// CATEGORIES
// ==================================================

async function loadCategories() {

    categories =
        await request(API.categories);

    renderCategories();

    renderCategoryOptions();
}


function renderCategories() {

    categoriesContainer.innerHTML = "";

    if (categories.length === 0) {

        categoriesContainer.innerHTML = `
            <div class="empty-state">
                No categories yet
            </div>
        `;

        return;
    }

    categories.forEach(category => {

        const element =
            document.createElement("div");

        element.className = "category-item";


        const name =
            document.createElement("span");

        name.className = "category-name";
        name.textContent = category.name;


        const actions =
            document.createElement("div");

        actions.className = "item-actions";


        const editButton =
            createButton(
                "Edit",
                "button-small"
            );

        editButton.onclick =
            () => startCategoryEditing(category);


        const deleteButton =
            createButton(
                "Delete",
                "button-small button-danger"
            );

        deleteButton.onclick =
            () => deleteCategory(category.id);


        actions.append(
            editButton,
            deleteButton
        );


        element.append(
            name,
            actions
        );

        categoriesContainer.appendChild(element);
    });
}


function renderCategoryOptions() {

    taskCategorySelect.innerHTML = "";

    if (categories.length === 0) {

        const option =
            document.createElement("option");

        option.textContent =
            "Create a category first";

        option.disabled = true;
        option.selected = true;

        taskCategorySelect.appendChild(option);

        taskSubmitButton.disabled = true;

        return;
    }

    taskSubmitButton.disabled = false;


    categories.forEach(category => {

        const option =
            document.createElement("option");

        option.value =
            category.id;

        option.textContent =
            category.name;

        taskCategorySelect.appendChild(option);
    });
}


categoryForm.addEventListener(
    "submit",
    async event => {

        event.preventDefault();

        const name =
            categoryNameInput.value.trim();

        if (!name) {
            return;
        }

        try {

            const body =
                JSON.stringify({
                    name: name
                });


            if (editingCategoryId === null) {

                await request(
                    API.categories,
                    {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body
                    }
                );

                showToast(
                    "Category created"
                );

            } else {

                await request(
                    `${API.categories}/${editingCategoryId}`,
                    {
                        method: "PUT",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body
                    }
                );

                showToast(
                    "Category updated"
                );
            }


            resetCategoryForm();

            await loadCategories();
            await loadTasks();

        } catch (error) {

            showToast(
                error.message,
                true
            );
        }
    }
);


function startCategoryEditing(category) {

    editingCategoryId =
        category.id;

    categoryNameInput.value =
        category.name;

    categorySubmitButton.textContent =
        "Save";

    categoryCancelButton
        .classList
        .remove("hidden");

    categoryNameInput.focus();
}


categoryCancelButton.addEventListener(
    "click",
    resetCategoryForm
);


function resetCategoryForm() {

    editingCategoryId = null;

    categoryForm.reset();

    categorySubmitButton.textContent =
        "Add category";

    categoryCancelButton
        .classList
        .add("hidden");
}


async function deleteCategory(id) {

    const confirmed =
        confirm(
            "Delete this category?"
        );

    if (!confirmed) {
        return;
    }

    try {

        await request(
            `${API.categories}/${id}`,
            {
                method: "DELETE"
            }
        );

        showToast(
            "Category deleted"
        );

        await loadCategories();
        await loadTasks();

    } catch (error) {

        showToast(
            "Cannot delete category. Delete its tasks first.",
            true
        );
    }
}


// ==================================================
// TASKS
// ==================================================

async function loadTasks() {

    const tasks =
        await request(API.tasks);

    renderTasks(tasks);
}


function renderTasks(tasks) {

    tasksContainer.innerHTML = "";

    taskCount.textContent =
        `${tasks.length} ${tasks.length === 1 ? "task" : "tasks"}`;


    if (tasks.length === 0) {

        tasksContainer.innerHTML = `
            <div class="empty-state">
                No tasks yet
            </div>
        `;

        return;
    }


    tasks.forEach(task => {

        const element =
            document.createElement("div");

        element.className =
            "task-item";


        const left =
            document.createElement("div");

        left.className =
            "task-content";


        const top =
            document.createElement("div");

        top.className =
            "task-title-row";


        const title =
            document.createElement("h3");

        title.textContent =
            task.title;


        const status =
            document.createElement("span");

        status.className =
            task.completed
                ? "badge badge-success"
                : "badge badge-pending";

        status.textContent =
            task.completed
                ? "Completed"
                : "Pending";


        top.append(
            title,
            status
        );


        const description =
            document.createElement("p");

        description.className =
            "task-description";

        description.textContent =
            task.description ||
            "No description";


        const category =
            document.createElement("span");

        category.className =
            "task-category";

        category.textContent =
            getCategoryName(task.categoryId);


        left.append(
            top,
            description,
            category
        );


        const actions =
            document.createElement("div");

        actions.className =
            "item-actions";


        const editButton =
            createButton(
                "Edit",
                "button-small"
            );

        editButton.onclick =
            () => startTaskEditing(task);


        const deleteButton =
            createButton(
                "Delete",
                "button-small button-danger"
            );

        deleteButton.onclick =
            () => deleteTask(task.id);


        actions.append(
            editButton,
            deleteButton
        );


        element.append(
            left,
            actions
        );

        tasksContainer.appendChild(element);
    });
}


// ==================================================
// CREATE / UPDATE TASK
// ==================================================

taskForm.addEventListener(
    "submit",
    async event => {

        event.preventDefault();


        const requestBody = {

            title:
                taskTitleInput.value.trim(),

            description:
                taskDescriptionInput.value.trim(),

            completed:
                taskCompletedInput.checked,

            categoryId:
                Number(taskCategorySelect.value)
        };


        try {

            if (editingTaskId === null) {

                await request(
                    API.tasks,
                    {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body:
                            JSON.stringify(requestBody)
                    }
                );

                showToast(
                    "Task created"
                );

            } else {

                await request(
                    `${API.tasks}/${editingTaskId}`,
                    {
                        method: "PUT",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body:
                            JSON.stringify(requestBody)
                    }
                );

                showToast(
                    "Task updated"
                );
            }


            resetTaskForm();

            await loadTasks();

        } catch (error) {

            showToast(
                error.message,
                true
            );
        }
    }
);


function startTaskEditing(task) {

    editingTaskId =
        task.id;


    taskTitleInput.value =
        task.title;

    taskDescriptionInput.value =
        task.description ?? "";

    taskCompletedInput.checked =
        task.completed;

    taskCategorySelect.value =
        task.categoryId;


    taskFormTitle.textContent =
        "Edit task";

    taskSubmitButton.textContent =
        "Save changes";

    taskCancelButton
        .classList
        .remove("hidden");


    taskTitleInput.focus();


    taskForm.scrollIntoView({
        behavior: "smooth",
        block: "center"
    });
}


taskCancelButton.addEventListener(
    "click",
    resetTaskForm
);


function resetTaskForm() {

    editingTaskId = null;

    taskForm.reset();


    taskFormTitle.textContent =
        "Create task";

    taskSubmitButton.textContent =
        "Add task";

    taskCancelButton
        .classList
        .add("hidden");


    if (categories.length > 0) {
        taskCategorySelect.value =
            categories[0].id;
    }
}


// ==================================================
// DELETE TASK
// ==================================================

async function deleteTask(id) {

    const confirmed =
        confirm(
            "Delete this task?"
        );

    if (!confirmed) {
        return;
    }


    try {

        await request(
            `${API.tasks}/${id}`,
            {
                method: "DELETE"
            }
        );

        showToast(
            "Task deleted"
        );

        await loadTasks();

    } catch (error) {

        showToast(
            error.message,
            true
        );
    }
}


// ==================================================
// HELPERS
// ==================================================

function getCategoryName(categoryId) {

    const category =
        categories.find(
            category =>
                category.id === categoryId
        );

    return category
        ? category.name
        : "No category";
}


function createButton(
    text,
    className
) {

    const button =
        document.createElement("button");

    button.type =
        "button";

    button.textContent =
        text;

    button.className =
        `button ${className}`;

    return button;
}


// ==================================================
// TOAST
// ==================================================

let toastTimeout;


function showToast(
    message,
    error = false
) {

    clearTimeout(
        toastTimeout
    );


    toast.textContent =
        message;

    toast.className =
        error
            ? "toast toast-error toast-visible"
            : "toast toast-success toast-visible";


    toastTimeout =
        setTimeout(
            () => {
                toast.className =
                    "toast";
            },
            2500
        );
}


// ==================================================
// INIT
// ==================================================

async function init() {

    try {

        await loadCategories();
        await loadTasks();

    } catch (error) {

        showToast(
            "Failed to load application data",
            true
        );
    }
}


init();