(ns aoc.y2020.d21-test
  (:require [aoc.y2020.d21 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [day-lines]]
            [clojure.test :refer :all]))

(deftest part-1-test
  (testing "example"
    (let [input ["mxmxvkd kfcds sqjhc nhms (contains dairy, fish)"
                 "trh fvjkl sbzzf mxmxvkd (contains dairy)"
                 "sqjhc fvjkl (contains soy)"
                 "sqjhc mxmxvkd sbzzf (contains fish)"]]
      (is (= 5 (part-1 input)))))
  (testing "input"
    (is (= 2436 (part-1 (day-lines 21))))))

(deftest part-2-test
  (testing "example"
    (let [input ["mxmxvkd kfcds sqjhc nhms (contains dairy, fish)"
                 "trh fvjkl sbzzf mxmxvkd (contains dairy)"
                 "sqjhc fvjkl (contains soy)"
                 "sqjhc mxmxvkd sbzzf (contains fish)"]]
      (is (= "mxmxvkd,sqjhc,fvjkl" (part-2 input)))))
  (testing "input"
    (is (= "dhfng,pgblcd,xhkdc,ghlzj,dstct,nqbnmzx,ntggc,znrzgs" (part-2 (day-lines 21))))))
