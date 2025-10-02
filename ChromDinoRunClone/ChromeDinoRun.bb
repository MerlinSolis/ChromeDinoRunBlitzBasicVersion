AppTitle "Google Chrome Dino Run"
Const SCREEN_WIDTH = 1100 : Const SCREEN_HEIGHT = 600
Graphics SCREEN_WIDTH,SCREEN_HEIGHT,0,2
SetBuffer BackBuffer()
Const FPS_CAP = 30
fps_timer = CreateTimer(FPS_CAP)
SeedRnd MilliSecs()



Const K_UP = 200 : Const K_W = 17
Const K_DOWN = 208 : Const K_S = 31
Const X_POS = 80
Const Y_POS = 310
Const Y_POS_DUCK = 340
Const JUMP_VEL# = 8.5
Const FONT_PATH$ = "Assets/Font/"
Const ASSET_PATH$ = "Assets/"


Global game_over_state = False
Global game_speed = 20
Global bg_x_pos = 0 : Global bg_y_pos = 380
Global points = 0
Global high_score = 0
Global death_count = 0
Global obstacle_counter = 0
bg_image = LoadImage(ASSET_PATH$+"Other/Track.png")
cloud_image = LoadImage(ASSET_PATH$+"Other/Cloud.png")

Global save_score_directory$ = CurrentDir$() + "high_score_data/"
file_in = OpenFile(save_score_directory$+"hi_score.txt")
If file_in = 0 Then
	file_out = WriteFile(save_score_directory$+"hi_score.txt")
	WriteInt file_out,high_score
	CloseFile file_out
	CloseFile file_in
Else
	high_score = ReadInt(file_in)
	CloseFile file_in
EndIf
	

Global font = LoadFont(FONT_PATH$+"Public Pixel.ttf",20)
SetFont font

Dim Small_Cactus_IMG_List(2)
Dim Large_Cactus_IMG_List(2)
Dim Bird_IMG_List(1)
For img_num = 1 To 3
	img_small = LoadImage(ASSET_PATH$ + "Cactus/SmallCactus"+Str(img_num)+".png")
	Small_Cactus_IMG_List((img_num-1)) = img_small
	img_large = LoadImage(ASSET_PATH$ + "Cactus/LargeCactus"+Str(img_num)+".png")
	Large_Cactus_IMG_List((img_num-1)) = img_large
	If img_num < 3 Then
		img_bird = LoadImage(ASSET_PATH$ + "Bird/Bird"+Str(img_num)+".png")
		Bird_IMG_List((img_num-1)) = img_bird
	EndIf
Next


Global dino_jump_img = LoadImage(ASSET_PATH$ + "Dino/DinoJump.png")
Dim Dino_Ducking_Frames(1)
Dim Dino_Running_Frames(1)
For img_num = 1 To 2
	img_duck = LoadImage(ASSET_PATH$+"Dino/DinoDuck"+Str(img_num)+".png")
	Dino_Ducking_Frames((img_num-1)) = img_duck
	img_run = LoadImage(ASSET_PATH$+"Dino/Dinorun"+Str(img_num)+".png")
	Dino_Running_Frames((img_num-1)) = img_run
Next

Type Player_Dino
	Field x,y
	Field image
	Field step_index
	Field dino_duck,dino_run,dino_jump
	Field x_position,y_position
	Field y_position_duck
	Field jumping_vel#
End Type
Function Setup_Player_Dino.Player_Dino()
	player_dino.Player_Dino = New Player_Dino
	player_dino\x_position = X_POS
	player_dino\y_position = Y_POS
	player_dino\y_position_duck = Y_POS_DUCK
	player_dino\step_index = 0
	player_dino\image = Dino_Running_Frames(player_dino\step_index)
	player_dino\x = player_dino\x_position
	player_dino\y = player_dino\y_position
	player_dino\dino_run = True
	player_dino\dino_duck = False
	player_dino\dino_jump = False
	player_dino\jumping_vel# = JUMP_VEL#
	Return player_dino.Player_Dino
End Function
Function Take_Player_Input(player_object.Player_Dino)
	If (KeyHit(K_UP) Or KeyHit(K_W)) And (Not player_object\dino_jump) Then
		player_object\dino_jump = True
		player_object\dino_run = False
		player_object\dino_duck = False
	ElseIf (KeyDown(K_DOWN) Or KeyDown(K_S)) And (Not player_object\dino_duck) Then
		player_object\dino_jump = False
		player_object\dino_run = False
		player_object\dino_duck = True
	ElseIf Not(player_object\dino_jump Or (KeyDown(K_DOWN) = True Or KeyDown(K_S) = True)) Then
		player_object\dino_jump = False
		player_object\dino_run = True
		player_object\dino_duck = False
	EndIf
End Function
Function Player_Dino_Duck(player_object.Player_Dino)
	player_object\image = Dino_Ducking_Frames(Floor(player_object\step_index / 5))
	player_object\y = player_object\y_position_duck
End Function
Function Player_Dino_Run(player_object.Player_Dino)
	player_object\image = Dino_Running_Frames(Floor(player_object\step_index / 5))
	player_object\y = player_object\y_position
End Function
Function Player_Dino_Jump(player_object.Player_Dino)
	player_object\image = dino_jump_img
	If player_object\dino_jump Then
		player_object\y = player_object\y - (player_object\jumping_vel# * 4)
		player_object\jumping_vel# = player_object\jumping_vel# - 0.8
		If player_object\jumping_vel# <= -JUMP_VEL# Then
			player_object\jumping_vel = JUMP_VEL#
			player_object\dino_jump = False
		EndIf
	EndIf
End Function
Function Update_Player_Dino(player_object.Player_Dino)
	player_object\step_index = player_object\step_index + 1
	If player_object\step_index >= 10 Then
		player_object\step_index = 0
	EndIf
	
	Take_Player_Input(player_object)
	
	If player_object\dino_run Then
		Player_Dino_Run(player_object)
	ElseIf player_object\dino_duck Then
		Player_Dino_Duck(player_object)
	ElseIf player_object\dino_jump Then
		Player_Dino_Jump(player_object)
	EndIf
	
End Function
Function Draw_Player_Dino(player_object.Player_Dino)
	DrawImage player_object\image,player_object\x,player_object\y
End Function


Type Cloud
	Field x,y
	Field image
	Field image_width
End Type
Function Setup_BG_Cloud.Cloud(cloud_image)
	cloud.Cloud = New Cloud
	cloud\image = cloud_image
	cloud\image_width = ImageWidth(cloud_image)
	cloud\x = GraphicsWidth() + Rand(800,1000)
	cloud\y = Rand(50,100)
	Return cloud.Cloud
End Function
Function Update_Cloud(cloud_object.Cloud)
	cloud_object\x = cloud_object\x - game_speed
	If cloud_object\x <= -cloud_object\image_width Then
		cloud_object\x = GraphicsWidth() + Rand(2500,3000)
		cloud_object\y = Rand(50,100)
	EndIf
End Function
Function Draw_Cloud(cloud_object.Cloud)
	DrawImage cloud_object\image,cloud_object\x,cloud_object\y
End Function


Type Obstacle
	Field x,y
	Field image
	Field obstacle_type$
	Field frame_index
End Type
Function Setup_Obstacle.Obstacle(obstacle_type$)
	obstacle.Obstacle = New Obstacle
	obstacle\obstacle_type$ = obstacle_type$
	obstacle\frame_index = 0
	Select obstacle\obstacle_type$
		Case "small_cactus"
			obstacle\image = Small_Cactus_IMG_List(Rand(0,2))
			obstacle\x = SCREEN_WIDTH
			obstacle\y = 325
		Case "large_cactus"
			obstacle\image = Large_Cactus_IMG_List(Rand(0,2))
			obstacle\x = SCREEN_WIDTH
			obstacle\y = 300
		Case "flying_bird"
			obstacle\image = Bird_IMG_List(obstacle\frame_index)
			obstacle\x = SCREEN_WIDTH
			obstacle\y = 250
	End Select
	obstacle_counter = obstacle_counter + 1
End Function
Function Obstacle_Update(obstacle_object.Obstacle)
	obstacle_object\x = obstacle_object\x - game_speed
	If obstacle_object\obstacle_type = "flying_bird" Then
		obstacle_object\frame_index = obstacle_object\frame_index + 1
		If obstacle_object\frame_index >= 10 Then
			obstacle_object\frame_index = 0
		EndIf
		obstacle_object\image = Bird_IMG_List(Floor(obstacle_object\frame_index / 5))
	EndIf
	If obstacle_object\x < -ImageWidth(obstacle_object\image) Then
		Delete obstacle_object
		obstacle_counter = obstacle_counter - 1
	EndIf
End Function
Function Obstacle_Draw(obstacle_object.Obstacle)
	DrawImage obstacle_object\image,obstacle_object\x,obstacle_object\y
End Function

player_dino.Player_Dino = Setup_Player_Dino()
cloud.Cloud = Setup_BG_Cloud(cloud_image)


Dim white(2) : white(0) = 255 : white(1) = 255 : white(2) = 255
ClsColor white(0),white(1),white(2)
Const ESC_KEY = 1
run = True
While run
	If KeyHit(ESC_KEY) Then
		run = False
	EndIf
	Cls
	WaitTimer(fps_timer)
	
	Select game_over_state
		Case True
			Game_Over_Menu()
		Case False
			Update_Draw_BG(bg_image)
			Update_Cloud(cloud)
			Draw_Cloud(cloud)
			
			Update_Player_Dino(player_dino)
			Draw_Player_Dino(player_dino)
			
			If obstacle_counter = 0 Then
				If Rand(0,2) = 0 Then
					Setup_Obstacle("small_cactus")
				ElseIf Rand(0,2) = 1 Then
					Setup_Obstacle("large_cactus")
				ElseIf Rand(0,2) = 2 Then
					Setup_Obstacle("flying_bird")
				EndIf
			EndIf
			
			For obstacle_object.Obstacle = Each Obstacle
				If ImagesCollide(player_dino\image,player_dino\x,player_dino\y,0,obstacle_object\image,obstacle_object\x,obstacle_object\y,0) Then
					Delay 2000
					death_count = death_count + 1
					game_over_state = True
					Exit
				EndIf
				Obstacle_Draw(obstacle_object)
				Obstacle_Update(obstacle_object)
			Next
			Color 0,0,0
			Score()
	End Select
	
	Flip
Wend
FlushKeys
WaitKey
End

Function Score()
	points = points + 1
	If points Mod 100 = 0 Then
		game_speed = game_speed + 1
	EndIf
	Color 0,0,0
	point_string$ = Str(points)
	high_score_string$ = Str(high_score)
	Text GraphicsWidth() - 100 -StringWidth(point_string$),40,"Score: "+point_string$,True,True
	Text GraphicsWidth()/2,40,"Hiscore: "+high_score_string$,True,True
End Function

Function Reset()
	death_count = 1
	game_over_state = False
	game_speed = 20
	points = 0
	
	For obstacle_object.Obstacle = Each Obstacle
		Delete obstacle_object
		obstacle_counter = obstacle_counter - 1
	Next
	
	For player_object.Player_Dino = Each Player_Dino
		player_object\x = player_object\x_position
		player_object\y = player_object\y_position
		player_object\step_index = 0
		player_object\dino_run = True
		player_object\dino_duck = False
		player_object\dino_jump = False
	Next
End Function

Function Game_Over_Menu()
	If game_over_state Then
		FlushKeys
		If points > high_score Then
			file_out = WriteFile(save_score_directory$+"hi_score.txt")
			high_score = points
			WriteInt file_out,high_score
			CloseFile file_out
		EndIf
		
		If death_count = 0 Then
			Color 0,0,0
			Text SCREEN_WIDTH / 2, SCREEN_HEIGHT / 2,"Press Any Key To Start!",True,True
		ElseIf death_count > 0 Then
			Text SCREEN_WIDTH / 2,SCREEN_HEIGHT / 2,"Press Any Key To Restart!",True,True
			Text SCREEN_WIDTH / 2,SCREEN_HEIGHT / 2 + 50,"Your Score: "+Str(points),True,True
			Text SCREEN_WIDTH / 2,SCREEN_HEIGHT / 2 + 100,"Hiscore: "+Str(high_score),True,True
		EndIf
		DrawImage Dino_Running_Frames(0),SCREEN_WIDTH / 2 - 20,SCREEN_HEIGHT / 2 - 140
		Flip
		WaitKey()
		If KeyHit(ESC_KEY) Then End
		FlushKeys
		Reset()
	EndIf
End Function

Function Update_Draw_BG(bg_image)
	image_width = ImageWidth(bg_image)
	DrawImage bg_image,bg_x_pos,bg_y_pos
	DrawImage bg_image,image_width + bg_x_pos,bg_y_pos
	bg_x_pos = bg_x_pos - game_speed
	If bg_x_pos <= -image_width Then
		bg_x_pos = 0
	EndIf
End Function

;~IDEal Editor Parameters:
;~C#Blitz3D