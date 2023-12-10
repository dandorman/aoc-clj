(ns aoc.y2022.d22
  (:require
    [clojure.string :as str]
    [dom-top.core :refer [loopr]]))

(defn neighbors [base [r c :as pos]]
  (let [height (count base)
        width (count (first base))
        left (->> c
                  (iterate #(mod (dec %) width))
                  (drop 1)
                  (take-while #(and (not= % c)
                                    (not= (get-in base [r %]) \#)))
                  (some #(when (= (get-in base [r %]) \.) [r %])))
        right (->> c
                   (iterate #(mod (inc %) width))
                   (drop 1)
                   (take-while #(and (not= % c)
                                     (not= (get-in base [r %]) \#)))
                   (some #(when (= (get-in base [r %]) \.) [r %])))
        up (->> r
                (iterate #(mod (dec %) height))
                (drop 1)
                (take-while #(and (not= % r)
                                  (not= (get-in base [% c]) \#)))
                (some #(when (= (get-in base [% c]) \.) [% c])))
        down (->> r
                  (iterate #(mod (inc %) height))
                  (drop 1)
                  (take-while #(and (not= % r)
                                    (not= (get-in base [% c]) \#)))
                  (some #(when (= (get-in base [% c]) \.) [% c])))]
    (cond-> {}
            left (assoc :left left)
            right (assoc :right right)
            up (assoc :up up)
            down (assoc :down down))))

(defn parse-board [lines]
  (let [width (apply max (map count lines))
        height (count lines)
        base (into []
                   (comp
                     (map #(apply str % (repeat (- width (count %)) \space)))
                     (map (partial apply vector)))
                   lines)]
    (loopr [board {}]
           [r (range height)
            c (range width)]
           (let [pos [r c]]
             (recur
               (if (= (get-in base pos) \.)
                 (assoc board pos (neighbors base pos))
                 board))))))

(let [v [ [0 1 2 3]
          [4 5 6 7]
          [8 9 :a :b]
          [:c :d :e :f]]]
  (->> v
       (partition 2)
       (mapv (fn [x]
               ;; my god
               (->> x
                    (map (partial partition 2))
                    (apply interleave)
                    (map vec)
                    (partition 2)
                    (map vec)
                    (into []))))))

; 0 => top
; 1 => front
; 2 => right
; 3 => back
; 4 => left
; 5 => bottom

; 0 3
; 1 2
; 2 1
; 3 0

(defn cube-neighbors [faces face-size face-mappings face-index row-index column-index]
  (let [[face-pos face-info] (get-in face-mappings face-index)
        right (if (<= face-size (inc column-index))
                (let [[other-face other-side] (:right face-info)
                      other-face (get-in faces other-face)
                      [next-char facing] (case other-side
                                           :right [[(- face-size row-index 1) (dec face-size)] :left]
                                           :down [[(dec face-size) row-index] :up]
                                           :left [[row-index 0] :right]
                                           :up [[0 (- face-size row-index 1)] :down])]
                  [])
                [face-index row-index (inc column-index) :right])
        down (if (<= face-size (inc row-index))
               (let [[other-face other-side] (:down face-info)
                     other-face (get-in faces other-face)
                     [next-char facing] (case other-side
                                          :right [[(- face-size row-index 1) (dec face-size)] :left]
                                          :down [[(dec face-size) row-index] :up]
                                          :left [[row-index 0] :right]
                                          :up [[0 (- face-size row-index 1)] :down])])
               [face-index (inc row-index) column-index :down])]))

(defn parse-cube [lines face-size face-mappings]
  (let [width (apply max (map count lines))
        height (count lines)
        base (into []
                   (comp
                     (map #(apply str % (repeat (- width (count %)) \space)))
                     (map (partial apply vector)))
                   lines)
        faces (->> base
                   (partition face-size)
                   (mapv (fn [x]
                           ; good lord
                           (->> x
                                (map (partial partition face-size))
                                (apply interleave)
                                (map vec)
                                (partition face-size)
                                (map vec)
                                (into [])))))]
    (loopr [cube {}]
           [face-index (range 6)
            [face-path face-info] (nth face-index face-mappings)
            row-index (range face-size)
            column-index (range face-size)]
           (assoc-in cube [face-index row-index column-index] (cube-neighbors faces face-size face-mappings face-index row-index column-index)))))

(defn parse-path [line]
  (->> line
       (re-seq #"\d+|[LR]")
       (map #(case %
               "R" :right
               "L" :left
               (Long/parseLong %)))))

(defn parse-input
  ([input]
   (let [[board _ [path]] (->> input
                               str/split-lines
                               (partition-by empty?))
         board (parse-board board)
         path (parse-path path)]
     [board path]))
  ([input face-size]
   (let [[faces _ [path]] (->> input str/split-lines (partition-by empty?))
         cube (parse-cube faces face-size)
         path (parse-path path)]
     [cube path])))

(def rotations {:left {:left :down
                       :right :up}
                :right {:left :up
                        :right :down}
                :up {:left :left
                     :right :right}
                :down {:left :right
                       :right :left}})

(defn rotate [{:keys [facing] :as state} direction]
  (assoc state :facing (get-in rotations [facing direction])))

(defn move [{:keys [board facing pos] :as state} amount]
  (assoc state :pos (reduce (fn [pos _]
                              (if-let [pos' (get-in board [pos facing])]
                                pos'
                                (reduced pos)))
                            pos
                            (range amount))))

(defn password [{facing :facing [row column] :pos}]
  (+ (get {:right 0 :down 1 :left 2 :up 3} facing)
     (* 1000 (inc row))
     (* 4 (inc column))))

(defn part-1 [input]
  (let [[board path] (parse-input input)
        column (->> board keys (filter #(zero? (first %))) (map second) (apply min))
        init {:board board :pos [0 column] :facing :right}]
    (password
      (reduce (fn [state instruction]
                (if (#{:left :right} instruction)
                  (rotate state instruction)
                  (move state instruction)))
              init
              path))))

(defn part-2 [input face-size]
  (let [[board path] (parse-input input face-size)]
    board))

(comment
  (require '[aoc.util :as u])
  (get-in (part-2 (u/input 2022 22 "example") 4 [[[0 2] {:right [[2 3] :right]
                                                         :down [[1 2] :up]
                                                         :left [[1 1] :up]
                                                         :up [[1 0] :up]}]
                                                 [[1 2] {:right [[2 3] :up]
                                                         :down [[2 2] :up]
                                                         :left [[1 1] :right]
                                                         :up [[0 2] :down]}]
                                                 [[2 3] {:right [[0 2] :right]
                                                         :down [[1 0] :left]
                                                         :left [[2 2] :right]
                                                         :up [[0 2] :right]}]
                                                 [[1 0] {:right [[1 1] :left]
                                                         :down [[2 2] :down]
                                                         :left [[2 3] :down]
                                                         :up [[0 2] :up]}]
                                                 [[1 1] {:right [[1 2] :left]
                                                         :down [[2 2] :left]
                                                         :left [[1 0] :right]
                                                         :up [[0 2] :left]}]
                                                 [[2 2] {:right [[2 3] :left]
                                                         :down [[1 0] :down]
                                                         :left [[1 1] :down]
                                                         :up [[1 2] :down]}]])
          [0 2]))
