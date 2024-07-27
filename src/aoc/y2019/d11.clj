(ns aoc.y2019.d11
  (:require
    [aoc.y2019.intcode :as intcode]
    [clojure.core.async :as a :refer [<!! >!! >!]]))

(def rotations {:left {0 :down 1 :up}
                :down {0 :right 1 :left}
                :right {0 :up 1 :down}
                :up {0 :left 1 :right}})

(defn move [pos dir]
  (case dir
    :left (update pos 0 + (- 1))
    :down (update pos 1 + 1)
    :right (update pos 0 + 1)
    :up (update pos 1 + (- 1))))

(defn move-robot [{:keys [pos dir white-panels program halted?] :as state}]
  (if halted?
    state
    (let [current-color (if (contains? white-panels pos) 1 0)
          [new-color rotation] (program current-color)
          halted? (= new-color -1)]
      (if halted?
        (assoc state :halted? true)
        (let [new-dir (get-in rotations [dir rotation])
              new-pos (move pos new-dir)]
          (-> state
              (update :panels (fnil conj #{}) new-pos)
              (assoc :pos new-pos)
              (assoc :dir new-dir)
              (update :white-panels #(if (= new-color 1) (conj % pos) (disj % pos)))))))))

(defn render* [{:keys [pos dir white-panels]}]
  (let [xs (conj (map first white-panels) (first pos))
        ys (conj (map second white-panels) (second pos))
        min-x (apply min xs)
        max-x (apply max xs)
        min-y (apply min ys)
        max-y (apply max ys)
        sb (StringBuilder.)]
    (doseq [y (range min-y (inc max-y))]
      (doseq [x (range min-x (inc max-x))]
        (cond
          (= pos [x y])
          (case dir
            :left (.append sb "<")
            :down (.append sb "v")
            :right (.append sb ">")
            :up (.append sb "^"))

          (contains? white-panels [x y])
          (.append sb "#")

          :else
          (.append sb ".")))
      (.append sb \newline))
    (str sb)))

(defn render [robot]
  (print (render* robot)))

(defn program-robot [program]
  (let [in (a/chan)
        out (a/chan)
        halted? (atom false)]
    (a/thread
      (intcode/execute program
                       :input-fn #(<!! in)
                       :output-fn #(>!! out %))
      (reset! halted? true)
      (>!! out :done)
      (a/close! in)
      (a/close! out))
    (fn [color]
      (if @halted?
        [-1 -1]
        (do
          (a/go (>! in color))
          (let [new-color (<!! out)]
            (if (= new-color :done)
              [-1 -1]
              (let [rotation (<!! out)]
                [new-color rotation]))))))))

(defn part-1 [input]
  (let [program (intcode/parse-input input)
        robot {:pos [0 0]
               :dir :up
               :white-panels #{}
               :panels #{[0 0]}
               :program (program-robot program)}]
    (->> robot
         (iterate move-robot)
         (drop-while #(not (:halted? %)))
         first
         :panels
         count)))

(defn part-2 [input]
  (let [program (intcode/parse-input input)
        robot {:pos [0 0]
               :dir :up
               :white-panels #{[0 0]}
               :panels #{[0 0]}
               :program (program-robot program)}]
    (->> robot
         (iterate move-robot)
         (drop-while #(not (:halted? %)))
         first
         render*)))
