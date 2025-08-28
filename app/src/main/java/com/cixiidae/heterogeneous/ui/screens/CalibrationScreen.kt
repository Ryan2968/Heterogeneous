package com.cixiidae.heterogeneous.ui.screens

import androidx.compose.runtime.Composable

/*
Individual Camera Parameter Estimation and Distortion Modeling
A standard calibration pattern, such as a checkerboard or an asymmetric circle grid, is used. A series of 15-20 images of this pattern are captured with each camera, ensuring a wide variety of poses (different positions, angles, and distances) to cover the entire field of view
for the camera's intrinsic parameters
The Intrinsic Matrix (K): A 3x3 matrix that models the camera's internal geometry
where (fx​,fy​) are the focal lengths in units of pixels, (cx​,cy​) is the principal point (the optical center of the image), and s is the skew coefficient
The Distortion Coefficients (D): A vector of coefficients that model the lens's non-linear distortions. The model includes terms for radial distortion (k1​,k2​,k3​,…) and tangential distortion (p1​,p2​)
Outputs: This stage yields the extrinsic parameters:
Rotation Matrix (R): A 3x3 matrix describing the rotation between the two camera coordinate frames.
Translation Vector (T): A 3x1 vector describing the displacement (baseline) between the two camera optical centers.
It also computes the Essential Matrix (E) and Fundamental Matrix (F), which algebraically encode this geometric relationship for subsequent use in the rectification process.
 */

@Composable
fun CalibrationScreen(){

}

