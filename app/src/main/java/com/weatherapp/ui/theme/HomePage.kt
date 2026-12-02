package com.weatherapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.weatherapp.R
import com.weatherapp.model.Forecast
import com.weatherapp.model.MainViewModel
import java.text.DecimalFormat
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications

@Composable
fun HomePage(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel
) {
    Column {
        val cityName = viewModel.city
        if (cityName == null) {
            Column(
                modifier = modifier.fillMaxSize()
                    .background(Color.Blue)
                    .wrapContentSize(Alignment.Center)
            ) {
                Text(
                    text = "Selecione uma cidade!",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.align(CenterHorizontally),
                    textAlign = TextAlign.Center,
                    fontSize = 28.sp
                )
            }
        } else {
                val city = viewModel.cities.find { it.name == cityName }
                val icon = if (city?.monitored == true) Icons.Filled.Notifications
                else Icons.Outlined.Notifications
                val weather = viewModel.weather(cityName)
                Row {
                    AsyncImage(
                        model = weather.imgUrl,
                        modifier = modifier.size(140.dp),
                        error = painterResource(id = R.drawable.loading),
                        contentDescription = "Imagem"
                    )
                    Column {
                        Spacer(modifier = modifier.size(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = cityName, fontSize = 28.sp)
                            Spacer(modifier = Modifier.size(12.dp))
                            Icon(
                                imageVector = icon,
                                contentDescription = "Monitorada?",
                                modifier = Modifier.size(32.dp).clickable {
                                    city?.let {
                                        viewModel.update(it.copy(monitored = !it.monitored))
                                    }
                                }
                            )
                        }
                        Spacer(modifier = modifier.size(12.dp))
                        Text(text = weather.desc, fontSize = 22.sp)
                        Spacer(modifier = modifier.size(12.dp))
                        Text(text = "Temp: " + weather.temp + "℃", fontSize = 22.sp)
                    }
                }
                viewModel.forecast(cityName)?.let { forecasts ->
                    LazyColumn {
                        items(items = forecasts, key = { it.date }) { forecast ->
                            ForecastItem(forecast, onClick = { })
                        }
                    }
                }
            }
        }
    }

@Composable
fun ForecastItem(
    forecast: Forecast,
    modifier: Modifier = Modifier,
    onClick: (Forecast) -> Unit
) {
    val format = DecimalFormat("#.0")
    val tempMin = format.format(forecast.tempMin)
    val tempMax = format.format(forecast.tempMax)
    Row(
        modifier = modifier.fillMaxWidth().padding(12.dp)
            .clickable(onClick = { onClick(forecast) }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = forecast.imgUrl,
            modifier = modifier.size(70.dp),
            error = painterResource(id = R.drawable.loading),
            contentDescription = "Imagem"
        )
        Spacer(modifier = modifier.size(16.dp))
        Column {
            Text(modifier = modifier, text = forecast.weather, fontSize = 24.sp)
            Row {
                Text(modifier = modifier, text = forecast.date, fontSize = 20.sp)
                Spacer(modifier = modifier.size(12.dp))
                Text(modifier = modifier, text = "Min: $tempMin℃", fontSize = 16.sp)
                Spacer(modifier = modifier.size(12.dp))
                Text(modifier = modifier, text = "Max: $tempMax℃", fontSize = 16.sp)
            }
        }
    }
}