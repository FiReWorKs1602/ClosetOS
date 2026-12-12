<template>
    <nav class="side-navigation-bar" :class="{ close: isClosed }">
        <div class="menu-bar">
            <div class="menu">
                <ul>
                    <li @click="toggleSidebar" style="cursor: pointer;">
                        <a>
                            <img src="../assets/icons/menu.svg" class="nav-icon" alt="menu" />
                        </a>
                    </li>
                </ul>
                <ul class ="manu-links">
                   <li class="nav-links" @click="openSideBar" style="cursor: pointer;">
                        <a href = "#">
                            <img src="../assets/icons/clothes-hanger.svg" class="nav-icon" alt="Display" />
                            <span class="text nac-text">Display</span>
                        </a>
                    </li>
                    <li class="nav-links" @click="openSideBar" style="cursor: pointer;">
                        <a href = "#">
                            <img src="../assets/icons/box.svg" class="nav-icon" alt="Closet" />
                            <span class="text nac-text">Closet</span>
                        </a>
                    </li>
                    <li class="nav-links" @click="openSideBar" style="cursor: pointer;">
                        <a href = "#">
                            <img src="../assets/icons/clothing-rack.svg" class="nav-icon" alt="Preview" />
                            <span class="text nac-text">preview</span>
                        </a>
                    </li>   
                </ul>
            </div>
            <div class="bottom-content">
                <li class="nav-links" @click="openSideBar" style="cursor: pointer;">
                    <a href = "#">
                        <img src="../assets/icons/settings.svg" class="nav-icon" alt="Settings" />
                        <span class="text nac-text">Settings</span>
                    </a>
                </li>
            </div>
        </div>
    </nav>
</template>

<script setup lang="ts">
import { ref } from 'vue';

const emit = defineEmits(['toggle']);
// Set to true if you want it closed by default, false if open by default
const isClosed = ref(true);

const toggleSidebar = () => {
    isClosed.value = !isClosed.value;
    emit('toggle', isClosed.value);
};

const openSideBar = () => {
    isClosed.value = false;
    emit('toggle', isClosed.value);
};
</script>

<style>
body {
    background-color: #e4e9f7; /* Put your desired background color here */
    margin: 0; /* Removes default white borders */
}
</style>

<style scoped>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}


.side-navigation-bar{
    --body-color: #e4e9f7;
    --shell-color: #ffffff;
    --primary-color: #695cfe;
    --primary-color-light: #f6f5ff;
    --toggle-color: #ddd;
    --text-color: #707070;

    position: fixed;
    top: 0;
    left: 0;
    height: 100%;
    width: 200px;
    background: #ffffff;
    padding: 10px 14px;
    transition: all 0.3s ease;
    z-index: 100;
    box-shadow: 0px 2px 100px 0px rgba(180, 177, 177, 0.11)
}

.close{
    width: 88px;
}

.side-navigation-bar li{
    height: 50px;
    display: flex;
    list-style: none;
    align-items: center;
    margin-top:auto
}

.nav-icon,
.text {
    color: #707070;
    transition: all 0.3s ease;
}


.nav-icon {
    min-width: 60px;
    border-radius: 6px;
    width: 24px;
    height: 24px;
    margin-right: 10px; /* Adds space between icon and text */
}
.text {
    font: 500 17px;
    white-space: nowrap;
    opacity: 1;
}

.side-navigation-bar.close .text {
    opacity: 0;
}

.side-navigation-bar li a{
    list-style: none;
    height: 100%;
    background: transparent;
    display: flex;
    align-items: center;
    height: 100%;
    width: 100%;
    border-radius: 6px;
    text-decoration: none;
    transition: all 0.3s ease;
}

.side-navigation-bar li a:hover {
    background-color: #b9b3ff;
}
.side-navigation-bar li a:hover .icon,
.side-navigation-bar li a:hover .text {
    color: #ffffff;
}

.menu-bar {
    height: calc(100% - 5px);
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    overflow-y: scroll;
}

.menu-bar::-webkit-scrollbar {
    display: none;
}


</style>

